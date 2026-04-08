package com.huspy.template.infra.jpa.specifications

import jakarta.persistence.criteria.Path
import jakarta.persistence.criteria.Predicate

fun <T : Comparable<T>> MutableList<Predicate>.handleIn(
    path: Path<T>,
    values: Set<T>?,
) {
    if (!values.isNullOrEmpty()) {
        this.add(path.`in`(values.toList()))
    }
}
