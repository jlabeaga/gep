package com.example.gep.infrastructure.persistence.client;

import com.example.gep.domain.client.Client;
import com.example.gep.infrastructure.persistence.PersistenceValueMappers;
import org.mapstruct.Mapper;

@Mapper
interface ClientEntityMapper extends PersistenceValueMappers {

    Client toDomain(ClientEntity entity);

    ClientEntity toEntity(Client client);
}
