package carnival.graph.ext



import spock.lang.Specification
import spock.lang.Unroll
import spock.lang.Shared

import org.apache.tinkerpop.gremlin.structure.T
import org.apache.tinkerpop.gremlin.tinkergraph.structure.TinkerFactory
import org.apache.tinkerpop.gremlin.tinkergraph.structure.TinkerGraph
import org.apache.tinkerpop.gremlin.process.traversal.Traversal
import org.apache.tinkerpop.gremlin.process.traversal.dsl.graph.GraphTraversalSource
import org.apache.tinkerpop.gremlin.process.traversal.dsl.graph.__

import carnival.graph.VertexModel
import carnival.graph.PropertyModel
import carnival.graph.EdgeModel
import carnival.graph.Base



/**
 *
 *
 */
class TinkerpopAnonExtensionsSpec extends Specification {

    ///////////////////////////////////////////////////////////////////////////
    // STATIC
    ///////////////////////////////////////////////////////////////////////////

    @VertexModel
    static enum VX {
        THING(
            vertexProperties:[PX.ID]
        )
    }

    @VertexModel
    static enum VX2 {
        THING(
            vertexProperties:[PX.ID]
        )
    }

    @EdgeModel
    static enum EX {
        IS_NOT
    }

    @EdgeModel
    static enum EX2{
        IS_NOT
    }

    @PropertyModel
    static enum PX {
        ID
    }

    @VertexModel
    static enum VX3 {
        SHIBA_INU,
        COLLIE (
            vertexProperties:[PX3.ID, PX3.DATE_OF_BIRTH]
        )
    }

    @PropertyModel
    static enum PX3 {
        ID,
        DATE_OF_BIRTH
    }

    static enum LOCAL_ID { ID1 }


    ///////////////////////////////////////////////////////////////////////////
    // FIELDS
    ///////////////////////////////////////////////////////////////////////////
    @Shared graph
    @Shared g


    ///////////////////////////////////////////////////////////////////////////
    // SET UP
    ///////////////////////////////////////////////////////////////////////////
    
    def setup() {
        graph = TinkerGraph.open()
        g = graph.traversal()

        /*[VX3.CLASS_OF_ALL_DOGS, VX3.COLLIE_CLASS, VX3.SHIBA_INU_CLASS].each {
            it.applyTo(graph, g)
        }*/
    } 


    def cleanup() {
        if (g) g.close()
        if (graph) graph.close()
    }




    ///////////////////////////////////////////////////////////////////////////
    // TESTS
    ///////////////////////////////////////////////////////////////////////////

    def "anonymous traversal date property"() {
        when:
        Date d1 = new Date()
        def v1 = VX3.COLLIE.instance().withProperties(
            PX3.ID, '1',
            PX3.DATE_OF_BIRTH, d1
        ).ensure(graph, g)

        Calendar cal = Calendar.getInstance();
        cal.setTime(d1);
        cal.add(Calendar.DAY_OF_MONTH, -1);

        Date d2 = cal.getTime();
        def v2 = VX3.COLLIE.instance().withProperties(
            PX3.ID, '2',
            PX3.DATE_OF_BIRTH, d2
        ).ensure(graph, g)

        then:
        d1 != d2
        d1.compareTo(d2) != 0

        when:
        def collie1 = g.V()
            .isa(VX3.COLLIE)
            .and(
                __.has(PX3.ID, '1'),
                __.has(PX3.DATE_OF_BIRTH, d1)
            )
        .toList()

        then:
        collie1
        collie1.size() == 1
        collie1[0] == v1
    }


    def "anonymous traversal isa union"() {
        when:
        def v1 = VX.THING.instance().withProperty(PX.ID, '58').ensure(graph, g)
        def v2 = VX2.THING.instance().withProperty(PX.ID, '59').ensure(graph, g)
        println "$v1 $v2"        
        
        /*

        def verts = g.V().union(
            __.hasLabel(VX.THING.label),
            __.hasLabel(VX2.THING.label),
        ).toList()

        def verts = g.V().union(
            __.has(Base.PX.ELEMENT_LABEL.label, VX.THING.label),
            __.has(Base.PX.ELEMENT_LABEL.label, VX2.THING.label),
        ).toList()

        */

        def verts = g.V().union(
            __.isa(VX.THING),
            __.isa(VX2.THING),
        ).toList()

        then:
        verts
        verts.size() == 2
    }


    def "anonymous traversal isa"() {
        when:
        def v1 = VX.THING.instance().withProperty(PX.ID, '58').ensure(graph, g)
        def v2 = VX.THING.instance().withProperty(PX.ID, '59').ensure(graph, g)
        def v3 = VX.THING.instance().withProperty(PX.ID, '60').ensure(graph, g)
        EX.IS_NOT.instance().from(v1).to(v2).create()
        EX.IS_NOT.instance().from(v3).to(v2).create()
        println "$v1 $v2 $v3"        
        def op = g.V(v1).repeat(__.both()).until(__.isa(VX.THING)).tryNext()

        then:
        op.isPresent()
    }


    def "anonymous traversal has string"() {
        when:
        def v1 = VX.THING.instance().withProperty(PX.ID, '58').ensure(graph, g)
        def v2 = VX.THING.instance().withProperty(PX.ID, '59').ensure(graph, g)
        def v3 = VX.THING.instance().withProperty(PX.ID, '60').ensure(graph, g)
        println "$v1 $v2 $v3"        

        def verts = g.V().union(
            __.has(PX.ID, '58'),
            __.has(PX.ID, '59')
        ).toList()

        then:
        verts
        verts.size() == 2
    }



    def "anonymous traversal out"() {
        when:
        def v1 = VX.THING.instance().withProperty(PX.ID, '58').ensure(graph, g)
        def v2 = VX.THING.instance().withProperty(PX.ID, '59').ensure(graph, g)
        def v3 = VX.THING.instance().withProperty(PX.ID, '60').ensure(graph, g)
        EX.IS_NOT.instance().from(v1).to(v2).create()
        EX.IS_NOT.instance().from(v3).to(v2).create()
        println "$v1 $v2 $v3"        
        def op = g.V(v1,v3).group().by(__.out(EX.IS_NOT)).tryNext()

        then:
        op.isPresent()

        when:
        def groups = op.get()
        groups.each { m -> println "$m" }

        then:
        groups.size() == 1
        groups.get(v2).size() == 2
        groups.get(v2).contains(v1)
        groups.get(v2).contains(v3)
    }

    def "anonymous edge steps respect direction and namespace"() {
        given:
        def from = VX.THING.instance().create(graph)
        def to = VX.THING.instance().create(graph)
        def edge = EX.IS_NOT.instance().from(from).to(to).create()
        EX.IS_NOT.instance().from(to).to(from).create()
        // Carnival normally encodes the namespace in the label. Force a label collision.
        from.addEdge(edge.label(), to, Base.PX.NAME_SPACE.label, EX2.IS_NOT.nameSpace)

        expect:
        EX.IS_NOT.nameSpace != EX2.IS_NOT.nameSpace
        g.V(from).local(__.outE(EX.IS_NOT)).toList() == [edge]
        g.V(to).local(__.inE(EX.IS_NOT)).toList() == [edge]
    }

    def "anonymous edge and vertex navigation accepts multiple definitions"() {
        given:
        def vertex = VX.THING.instance().create(graph)
        def outNeighbor = VX.THING.instance().create(graph)
        def inNeighbor = VX.THING.instance().create(graph)
        def outgoing = EX.IS_NOT.instance().from(vertex).to(outNeighbor).create()
        def incoming = EX2.IS_NOT.instance().from(inNeighbor).to(vertex).create()
        vertex.addEdge(EX.IS_NOT.label, outNeighbor, Base.PX.NAME_SPACE.label, EX2.IS_NOT.nameSpace)

        expect:
        g.V(vertex).local(__.outE(EX.IS_NOT, EX2.IS_NOT)).toList() == [outgoing]
        g.V(vertex).local(__.inE(EX.IS_NOT, EX2.IS_NOT)).toList() == [incoming]
        g.V(vertex).local(__.bothE(EX.IS_NOT, EX2.IS_NOT, EX.IS_NOT)).toList().countBy { it } ==
            [(outgoing): 1, (incoming): 1]
        g.V(vertex).local(__.out(EX.IS_NOT, EX2.IS_NOT)).toList() == [outNeighbor]
        g.V(vertex).local(__."in"(EX.IS_NOT, EX2.IS_NOT)).toList() == [inNeighbor]
        g.V(vertex).local(__.both(EX.IS_NOT, EX2.IS_NOT, EX.IS_NOT)).toList().countBy { it } ==
            [(outNeighbor): 1, (inNeighbor): 1]
    }

    def "anonymous isa accepts multiple vertex and edge definitions"() {
        given:
        def firstVertex = VX.THING.instance().create(graph)
        def secondVertex = VX2.THING.instance().create(graph)
        def thirdVertex = VX3.SHIBA_INU.instance().create(graph)
        VX3.COLLIE.instance().create(graph)
        def firstEdge = EX.IS_NOT.instance().from(firstVertex).to(secondVertex).create()
        def secondEdge = EX2.IS_NOT.instance().from(firstVertex).to(secondVertex).create()

        expect:
        g.V().where(__.isa(VX.THING, VX2.THING, VX3.SHIBA_INU)).toSet() ==
            [firstVertex, secondVertex, thirdVertex] as Set
        g.E().where(__.isa(EX.IS_NOT, EX2.IS_NOT, EX.IS_NOT)).toSet() == [firstEdge, secondEdge] as Set
    }

    def "anonymous hasNot filters by property definition"() {
        given:
        def withId = VX.THING.instance().withProperty(PX.ID, '58').create(graph)
        def withoutId = VX.THING.instance().create(graph)

        expect:
        g.V(withId, withoutId).where(__.hasNot(PX.ID)).toList() == [withoutId]
    }

    def "anonymous matchesOn compares the same property definition"() {
        given:
        def reference = VX.THING.instance().withProperty(PX.ID, '58').create(graph)
        def matching = VX.THING.instance().withProperty(PX.ID, '58').create(graph)
        def different = VX.THING.instance().withProperty(PX.ID, '59').create(graph)
        def missing = VX.THING.instance().create(graph)

        expect:
        g.V(matching, different, missing).where(__.matchesOn(PX.ID, reference)).toList() == [matching]
        g.V(matching, different, missing).where(__.matchesOn(PX.ID, missing)).toList() == [missing]
    }

    def "anonymous matchesOn compares different property definitions"() {
        given:
        def birth = new Date(0)
        def reference = VX3.COLLIE.instance().withProperty(PX3.DATE_OF_BIRTH, birth).create(graph)
        def matching = VX.THING.instance().withProperty(PX.ID, birth).create(graph)
        def different = VX.THING.instance().withProperty(PX.ID, new Date(1)).create(graph)
        def missing = VX.THING.instance().create(graph)
        def referenceWithoutBirthDate = VX3.COLLIE.instance().create(graph)

        expect:
        g.V(matching, different, missing)
            .where(__.matchesOn(PX.ID, reference, PX3.DATE_OF_BIRTH)).toList() == [matching]
        g.V(matching, different, missing)
            .where(__.matchesOn(PX.ID, referenceWithoutBirthDate, PX3.DATE_OF_BIRTH)).toList() == [missing]
    }

    def "anonymous #step accepts multiple property definitions"() {
        given:
        def collie = VX3.COLLIE.instance().withProperties(
            PX3.ID, '58',
            PX3.DATE_OF_BIRTH, new Date(0)
        ).create(graph)

        expect:
        g.V(collie).local(__."$step"(PX3.ID, PX3.DATE_OF_BIRTH)).toList() ==
            g.V(collie).local(__."$step"(PX3.ID.label, PX3.DATE_OF_BIRTH.label)).toList()

        where:
        step << ['properties', 'values', 'valueMap', 'elementMap', 'propertyMap']
    }

    def "anonymous #step accepts a single property definition"() {
        given:
        def collie = VX3.COLLIE.instance().withProperties(
            PX3.ID, '58',
            PX3.DATE_OF_BIRTH, new Date(0)
        ).create(graph)

        expect:
        g.V(collie).local(__."$step"(PX3.ID)).toList() ==
            g.V(collie).local(__."$step"(PX3.ID.label)).toList()

        where:
        step << ['properties', 'values', 'valueMap', 'elementMap', 'propertyMap']
    }

}





