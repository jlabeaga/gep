package com.example.gep.application.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

import com.example.gep.application.client.ClientService.ClientCommand;
import com.example.gep.application.client.ClientService.ClientView;
import com.example.gep.domain.catalog.Sector;
import com.example.gep.domain.catalog.SectorRepository;
import com.example.gep.domain.client.Client;
import com.example.gep.domain.client.ClientRepository;
import com.example.gep.domain.client.TaxId;
import com.example.gep.domain.shared.Code;
import com.example.gep.domain.shared.DuplicateResourceException;
import com.example.gep.domain.shared.ResourceNotFoundException;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ClientServiceTest {

    private static final Sector BANKING = new Sector(1L, Code.of("BANKING"), "Banking", 0L);
    private static final Sector HEALTH = new Sector(2L, Code.of("HEALTH"), "Healthcare", 0L);
    private static final Client BANK = new Client(10L, "Bank", TaxId.of("A58102344"), 1L, 0L);

    @Mock
    ClientRepository clients;

    @Mock
    SectorRepository sectors;

    @InjectMocks
    ClientService service;

    @Test
    void list_adds_the_sector_name_to_each_client() {
        given(sectors.findAll()).willReturn(List.of(BANKING, HEALTH));
        given(clients.findAll()).willReturn(List.of(BANK));

        assertThat(service.list()).extracting(ClientView::sectorName).containsExactly("Banking");
    }

    @Test
    void create_saves_the_client_in_an_existing_sector() {
        given(clients.findByTaxId(TaxId.of("B83204172"))).willReturn(Optional.empty());
        given(sectors.findById(2L)).willReturn(Optional.of(HEALTH));
        given(clients.save(any())).willAnswer(invocation -> invocation.getArgument(0));

        ClientView created = service.create(new ClientCommand("Clinic", "b83204172", 2L));

        assertThat(created.client().getTaxId().value()).isEqualTo("B83204172");
        assertThat(created.sectorName()).isEqualTo("Healthcare");
    }

    @Test
    void create_fails_when_the_tax_id_belongs_to_another_client() {
        given(clients.findByTaxId(TaxId.of("A58102344"))).willReturn(Optional.of(BANK));

        assertThatThrownBy(() -> service.create(new ClientCommand("Copy", "A58102344", 1L)))
                .isInstanceOf(DuplicateResourceException.class)
                .extracting("code").isEqualTo(ClientService.TAX_ID_DUPLICATED);
        then(clients).should(never()).save(any());
    }

    @Test
    void create_fails_when_the_sector_does_not_exist() {
        given(clients.findByTaxId(any())).willReturn(Optional.empty());
        given(sectors.findById(99L)).willReturn(Optional.empty());

        assertThatThrownBy(() -> service.create(new ClientCommand("Clinic", "B83204172", 99L)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void update_moves_the_client_to_another_sector() {
        given(clients.findById(10L)).willReturn(Optional.of(new Client(10L, "Bank", TaxId.of("A58102344"), 1L, 0L)));
        given(clients.findByTaxId(TaxId.of("A58102344"))).willReturn(Optional.of(BANK));
        given(sectors.findById(2L)).willReturn(Optional.of(HEALTH));
        given(clients.save(any())).willAnswer(invocation -> invocation.getArgument(0));

        ClientView updated = service.update(10L, new ClientCommand("Bank Health", "A58102344", 2L), 0L);

        assertThat(updated.client().getSectorId()).isEqualTo(2L);
        assertThat(updated.sectorName()).isEqualTo("Healthcare");
    }
}
