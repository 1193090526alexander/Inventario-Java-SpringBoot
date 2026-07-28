package com.helmer.inventario.mapper;


public interface GenericEntityMapper<D, E> {

    E toEntity(D domain);

    D toDomain(E entity);
}