package workshop.service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import workshop.dto.WorkshopPartDTO;
import workshop.port.WorkshopPartPort;

/**
 * Warstwa logiki biznesowej dla części warsztatowych — waliduje dane wejściowe i deleguje persystencję do WorkshopPartPort.
 */
public class WorkshopPartService {

    private final WorkshopPartPort partPort;

    public WorkshopPartService(WorkshopPartPort partPort) {
        this.partPort = Objects.requireNonNull(partPort, "WorkshopPartPort nie może być null");
    }

    public WorkshopPartDTO addPart(String nazwa, int ilosc) {
        if (nazwa == null || nazwa.isBlank()) {
            throw new IllegalArgumentException("Nazwa części nie może być pusta");
        }
        if (ilosc < 0) {
            throw new IllegalArgumentException("Ilość części nie może być ujemna: " + ilosc);
        }
        return partPort.save(new WorkshopPartDTO(nazwa.trim(), ilosc));
    }

    public List<WorkshopPartDTO> getAllParts() {
        return partPort.findAll();
    }

    public Optional<WorkshopPartDTO> getPartById(Integer id) {
        validateId(id);
        return partPort.findById(id);
    }

    public void removePart(Integer id) {
        validateId(id);
        partPort.deleteById(id);
    }

    private void validateId(Integer id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID części musi być liczbą dodatnią: " + id);
        }
    }
}
