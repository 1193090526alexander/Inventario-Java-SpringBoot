package com.helmer.inventario.mapper;

public interface GenericDtoMapper<D, M>{
    M toDomain(D dto);

    D toDto(M domain);
}
