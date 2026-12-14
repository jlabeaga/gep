package com.example.gep.application.client;

import com.example.gep.domain.catalog.Sector;
import com.example.gep.domain.catalog.SectorRepository;
import com.example.gep.domain.client.Client;
import com.example.gep.domain.client.ClientRepository;
import com.example.gep.domain.client.TaxId;
import com.example.gep.domain.shared.ConcurrentModificationException;
import com.example.gep.domain.shared.DuplicateResourceException;
import com.example.gep.domain.shared.ResourceNotFoundException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Client use cases. Reads return {@link ClientView}: the client plus the name of its sector, so the
 * UI doesn't need a second request per row.
 */
@Service
@Transactional
public class ClientService {

    public static final String TAX_ID_DUPLICATED = "CLIENT_TAX_ID_DUPLICATED";

    private final ClientRepository clients;
    private final SectorRepository sectors;

    public ClientService(ClientRepository clients, SectorRepository sectors) {
        this.clients = clients;
        this.sectors = sectors;
    }

    /** Input to create or update a client. */
    public record ClientCommand(String name, String taxId, Long sectorId) {
    }

    /** Read model: client + sector name. */
    public record ClientView(Client client, String sectorName) {
    }

    @Transactional(readOnly = true)
    public List<ClientView> list() {
        // Sectors are a small catalog: one query and an in-memory join instead of N queries
        Map<Long, String> sectorNames = sectors.findAll().stream()
                .collect(Collectors.toMap(Sector::getId, Sector::getName));
        return clients.findAll().stream()
                .map(client -> new ClientView(client, sectorNames.get(client.getSectorId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public ClientView get(Long id) {
        return view(find(id));
    }

    public ClientView create(ClientCommand command) {
        TaxId taxId = TaxId.of(command.taxId());
        ensureTaxIdIsFree(taxId, null);
        Sector sector = findSector(command.sectorId());
        Client saved = clients.save(Client.create(command.name(), taxId, sector.getId()));
        return new ClientView(saved, sector.getName());
    }

    public ClientView update(Long id, ClientCommand command, Long expectedVersion) {
        Client client = find(id);
        ConcurrentModificationException.check("Client", id, client.getVersion(), expectedVersion);
        TaxId taxId = TaxId.of(command.taxId());
        ensureTaxIdIsFree(taxId, id);
        Sector sector = findSector(command.sectorId());
        client.update(command.name(), taxId, sector.getId());
        return new ClientView(clients.save(client), sector.getName());
    }

    public void delete(Long id) {
        find(id);
        clients.deleteById(id);
    }


    private ClientView view(Client client) {
        return new ClientView(client, findSector(client.getSectorId()).getName());
    }

    private Client find(Long id) {
        return clients.findById(id).orElseThrow(() -> new ResourceNotFoundException("Client", id));
    }

    private Sector findSector(Long sectorId) {
        return sectors.findById(sectorId).orElseThrow(() -> new ResourceNotFoundException("Sector", sectorId));
    }

    private void ensureTaxIdIsFree(TaxId taxId, Long ownId) {
        clients.findByTaxId(taxId)
                .filter(existing -> !existing.getId().equals(ownId))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException(TAX_ID_DUPLICATED, "Tax id " + taxId + " is already used");
                });
    }
}
