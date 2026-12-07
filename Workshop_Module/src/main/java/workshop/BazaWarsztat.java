//JAVA 17+
//DEPS com.h2database:h2:2.1.214
//SOURCES dto/WorkshopPartDTO.java port/CrudPort.java port/WorkshopPartPort.java service/WorkshopPartService.java adapter/JdbcHelper.java adapter/DatabaseAdapter.java
package workshop;

import java.util.List;
import workshop.adapter.DatabaseAdapter;
import workshop.dto.WorkshopPartDTO;
import workshop.port.WorkshopPartPort;
import workshop.service.WorkshopPartService;

/**
 * Punkt wejścia CLI i Composition Root modułu — składa zależności (Adapter -> Port -> Service) i obsługuje wejście/wyjście konsoli.
 */
public class BazaWarsztat {

    public static void main(String[] args) {
        try {
            WorkshopPartPort partPort = new DatabaseAdapter();
            WorkshopPartService partService = new WorkshopPartService(partPort);

            for (int i = 0; i < args.length; i++) {
                partService.addPart(args[i], i + 1);
            }

            List<WorkshopPartDTO> parts = partService.getAllParts();
            System.out.println("ID\tNAZWA\tILOSC");
            for (WorkshopPartDTO part : parts) {
                System.out.println(part.id() + "\t" + part.nazwa() + "\t" + part.ilosc());
            }
        } catch (RuntimeException e) {
            System.err.println(e.getMessage());
            System.exit(1);
        }
    }
}
