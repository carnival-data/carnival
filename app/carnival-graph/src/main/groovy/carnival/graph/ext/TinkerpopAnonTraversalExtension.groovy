package carnival.graph.ext



import org.slf4j.Logger
import org.slf4j.LoggerFactory

import java.sql.Timestamp
import java.text.SimpleDateFormat

import groovy.transform.EqualsAndHashCode

import org.apache.tinkerpop.gremlin.process.traversal.util.DefaultTraversal
import org.apache.tinkerpop.gremlin.process.traversal.dsl.graph.GraphTraversal
import org.apache.tinkerpop.gremlin.process.traversal.dsl.graph.__
import org.apache.tinkerpop.gremlin.process.traversal.Order
import org.apache.tinkerpop.gremlin.structure.Vertex

import carnival.graph.EdgeDefinition
import carnival.graph.VertexDefinition
import carnival.graph.PropertyDefinition
import carnival.graph.Base



/** 
 * Extensions to the Tinkerpop Gremlin graph traversal language that enable the use of 
 * Carnival objects in anonymous Gremlin treversals.  See TinkerpopTraversalExtension
 * for descriptions of the step logic.
 *
 * @see TinkerpopTraversalExtension
 *
 */
class TinkerpopAnonTraversalExtension {

    /** @see TinkerpopTraversalExtension#out(DefaultTraversal, EdgeDefinition) */
    static GraphTraversal out(__ traversal, EdgeDefinition edef) {
        TinkerpopTraversalExtension.out(__.start(), edef)
    }

    static GraphTraversal out(__ traversal, EdgeDefinition first, EdgeDefinition second, EdgeDefinition... rest) {
        TinkerpopTraversalExtension.out(__.start(), first, second, rest)
    }

    /** @see TinkerpopTraversalExtension#outE(DefaultTraversal, EdgeDefinition) */
    static GraphTraversal outE(__ traversal, EdgeDefinition edef) {
        TinkerpopTraversalExtension.outE(__.start(), edef)
    }

    static GraphTraversal outE(__ traversal, EdgeDefinition first, EdgeDefinition second, EdgeDefinition... rest) {
        TinkerpopTraversalExtension.outE(__.start(), first, second, rest)
    }

    /** @see TinkerpopTraversalExtension#both(DefaultTraversal, EdgeDefinition) */
    static GraphTraversal both(__ traversal, EdgeDefinition edef) {
        TinkerpopTraversalExtension.both(__.start(), edef)
    }

    static GraphTraversal both(__ traversal, EdgeDefinition first, EdgeDefinition second, EdgeDefinition... rest) {
        TinkerpopTraversalExtension.both(__.start(), first, second, rest)
    }

    /** @see TinkerpopTraversalExtension#both(DefaultTraversal, EdgeDefinition) */
    static GraphTraversal bothE(__ traversal, EdgeDefinition edef) {
        __.bothE(edef.label).has(Base.PX.NAME_SPACE.label, edef.nameSpace)
    }

    static GraphTraversal bothE(__ traversal, EdgeDefinition first, EdgeDefinition second, EdgeDefinition... rest) {
        TinkerpopTraversalExtension.bothE(__.start(), first, second, rest)
    }

    /** @see TinkerpopTraversalExtension#in(DefaultTraversal, EdgeDefinition) */
    static GraphTraversal "in"(__ traversal, EdgeDefinition edef) {
        TinkerpopTraversalExtension."in"(__.start(), edef)
    }

    static GraphTraversal "in"(__ traversal, EdgeDefinition first, EdgeDefinition second, EdgeDefinition... rest) {
        TinkerpopTraversalExtension."in"(__.start(), first, second, rest)
    }

    /** @see TinkerpopTraversalExtension#inE(DefaultTraversal, EdgeDefinition) */
    static GraphTraversal inE(__ traversal, EdgeDefinition edef) {
        TinkerpopTraversalExtension.inE(__.start(), edef)
    }

    static GraphTraversal inE(__ traversal, EdgeDefinition first, EdgeDefinition second, EdgeDefinition... rest) {
        TinkerpopTraversalExtension.inE(__.start(), first, second, rest)
    }

    /** @see TinkerpopTraversalExtension#isa(DefaultTraversal, VertexDefinition) */
    static GraphTraversal isa(__ traversal, VertexDefinition vdef) {
        //__.hasLabel(vdef.label).has(Base.PX.NAME_SPACE.label, vdef.nameSpace)
        //println "traversal: ${traversal}"
        __.has(Base.PX.ELEMENT_LABEL, vdef.label)
        .has(Base.PX.NAME_SPACE.label, vdef.nameSpace)
    }

    /** @see TinkerpopTraversalExtension#isa(DefaultTraversal, EdgeDefinition) */
    static GraphTraversal isa(__ traversal, EdgeDefinition edef) {
        //__.hasLabel(edef.label).has(Base.PX.NAME_SPACE.label, edef.nameSpace)
        __.has(Base.PX.ELEMENT_LABEL, edef.label)
        .has(Base.PX.NAME_SPACE.label, edef.nameSpace)
    }

    /** Filters vertices that match any of the supplied definitions. */
    static GraphTraversal isa(__ traversal, VertexDefinition first, VertexDefinition second, VertexDefinition... rest) {
        TinkerpopTraversalExtension.isa(__.start(), first, second, rest)
    }

    /** Filters edges that match any of the supplied definitions. */
    static GraphTraversal isa(__ traversal, EdgeDefinition first, EdgeDefinition second, EdgeDefinition... rest) {
        TinkerpopTraversalExtension.isa(__.start(), first, second, rest)
    }

    /** @see TinkerpopTraversalExtension#has(DefaultTraversal, PropertyDefinition) */
    static GraphTraversal has(__ traversal, PropertyDefinition pdef) {
        __.has(pdef.label)
    }

    /** @see TinkerpopTraversalExtension#hasNot(DefaultTraversal, PropertyDefinition) */
    static GraphTraversal hasNot(__ traversal, PropertyDefinition pdef) {
        TinkerpopTraversalExtension.hasNot(__.start(), pdef)
    }

    /** @see TinkerpopTraversalExtension#has(DefaultTraversal, PropertyDefinition, Enum) */
    static GraphTraversal has(__ traversal, PropertyDefinition pdef, Enum value) {
        __.has(pdef.label, value.name())
    }

    /** @see TinkerpopTraversalExtension#has(DefaultTraversal, PropertyDefinition, Object) */
    static GraphTraversal has(__ traversal, PropertyDefinition pdef, Object value) {
        //println "__: ${__}"
        //println "traversal: ${traversal}"
        //println "pdef: ${pdef}"
        //println "value: ${value}"
        __.has(pdef.label, value)
    }

    /** @see TinkerpopTraversalExtension#has(DefaultTraversal, PropertyDefinition, Object) */
    static GraphTraversal properties(__ traversal, PropertyDefinition pdef) {
        __.properties(pdef.label)
    }

    /** @see TinkerpopTraversalExtension#has(DefaultTraversal, PropertyDefinition, Object) */
    static GraphTraversal values(__ traversal, PropertyDefinition pdef) {
        __.values(pdef.label)
    }

    static GraphTraversal properties(__ traversal, PropertyDefinition first, PropertyDefinition... rest) {
        TinkerpopTraversalExtension.properties(__.start(), first, rest)
    }

    static GraphTraversal values(__ traversal, PropertyDefinition first, PropertyDefinition... rest) {
        TinkerpopTraversalExtension.values(__.start(), first, rest)
    }

    static GraphTraversal valueMap(__ traversal, PropertyDefinition first, PropertyDefinition... rest) {
        TinkerpopTraversalExtension.valueMap(__.start(), first, rest)
    }

    static GraphTraversal elementMap(__ traversal, PropertyDefinition first, PropertyDefinition... rest) {
        TinkerpopTraversalExtension.elementMap(__.start(), first, rest)
    }

    static GraphTraversal propertyMap(__ traversal, PropertyDefinition first, PropertyDefinition... rest) {
        TinkerpopTraversalExtension.propertyMap(__.start(), first, rest)
    }

    /** @see TinkerpopTraversalExtension#matchesOn(DefaultTraversal, PropertyDefinition, Vertex) */
    static GraphTraversal matchesOn(__ traversal, PropertyDefinition pdef, Vertex vertex) {
        TinkerpopTraversalExtension.matchesOn(__.start(), pdef, vertex)
    }

    /** @see TinkerpopTraversalExtension#matchesOn(DefaultTraversal, PropertyDefinition, Vertex, PropertyDefinition) */
    static GraphTraversal matchesOn(__ traversal, PropertyDefinition traversalPdef, Vertex vertex, PropertyDefinition vertexPdef) {
        TinkerpopTraversalExtension.matchesOn(__.start(), traversalPdef, vertex, vertexPdef)
    }

    /*
    static GraphTraversal has(__ traversal, PropertyDefinition pdef, String value) {
        traversal.has(pdef.label, value)
    }
    static GraphTraversal has(__ traversal, PropertyDefinition pdef, Date value) {
        traversal.has(pdef.label, value)
    }
    */

    /* these methods are not part of the __ specification and have been removed.
    static GraphTraversal by(__ traversal, PropertyDefinition pdef) {
        __.by(pdef.label)
    }
    static GraphTraversal by(__ traversal, PropertyDefinition pdef, Order orderBy) {
        __.by(pdef.label, orderBy)
    }*/

}
