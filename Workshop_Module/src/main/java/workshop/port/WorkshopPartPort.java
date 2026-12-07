package workshop.port;

import workshop.dto.WorkshopPartDTO;

/**
 * Dedykowany port dostępu do danych dla części warsztatowych, rozszerzający generyczny CrudPort.
 */
public interface WorkshopPartPort extends CrudPort<WorkshopPartDTO, Integer> {
    // Miejsce na przyszłe metody specyficzne dla części, np. findByNazwa(String nazwa)
}
