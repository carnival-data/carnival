package carnival.core

import carnival.core.graph.GremlinTraitUtilities
import org.apache.tinkerpop.gremlin.process.traversal.dsl.graph.GraphTraversalSource
import org.apache.tinkerpop.gremlin.structure.Graph
import org.apache.tinkerpop.gremlin.structure.Transaction
import spock.lang.Specification

class GremlinStrictTransactionsSpec extends Specification {
    Transaction transaction = Mock()
    Graph graph = Stub {
        features() >> Stub(Graph.Features) {
            graph() >> Stub(Graph.Features.GraphFeatures) {
                supportsTransactions() >> true
            }
        }
        tx() >> transaction
    }
    GraphTraversalSource traversal = new GraphTraversalSource(graph)

    def cleanup() {
        traversal.close()
    }

    void 'strict Gremlin work propagates a final commit failure and rolls back'() {
        given:
        def commitFailure = new IllegalStateException('commit failed')

        when:
        GremlinTraitUtilities.withStrictTransactions {
            GremlinTraitUtilities.withGremlin(graph, traversal) { it }
        }

        then:
        3 * transaction.isOpen() >>> [false, true, true]
        1 * transaction.open()
        1 * transaction.commit() >> { throw commitFailure }
        1 * transaction.rollback()
        def failure = thrown(IllegalStateException)
        failure.is(commitFailure)
        !GremlinTraitUtilities.isStrictTransactions()
    }

    void 'strict Gremlin work preserves the build failure if rollback also fails'() {
        given:
        def buildFailure = new AssertionError((Object) 'build failed')
        def rollbackFailure = new IllegalStateException('rollback failed')

        when:
        GremlinTraitUtilities.withStrictTransactions {
            GremlinTraitUtilities.withGremlin(graph, traversal) { throw buildFailure }
        }

        then:
        2 * transaction.isOpen() >>> [false, true]
        1 * transaction.open()
        1 * transaction.rollback() >> { throw rollbackFailure }
        0 * transaction.commit()
        def failure = thrown(AssertionError)
        failure.is(buildFailure)
        failure.suppressed.toList() == [rollbackFailure]
        !GremlinTraitUtilities.isStrictTransactions()
    }
}
