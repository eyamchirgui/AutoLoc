package tn.esprit.autoloc.service;

import java.util.List;
import tn.esprit.autoloc.dto.ClientRequest;
import tn.esprit.autoloc.dto.ClientResponse;
import tn.esprit.autoloc.dto.TopClientResponse;

public interface IClientService {

    ClientResponse create(ClientRequest request);

    ClientResponse findById(Long id);

    List<ClientResponse> findAll();

    ClientResponse update(Long id, ClientRequest request);

    void deleteById(Long id);

    List<TopClientResponse> findTop5ClientsByReservations();
}