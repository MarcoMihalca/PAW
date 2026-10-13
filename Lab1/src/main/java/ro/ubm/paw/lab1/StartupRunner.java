package ro.ubm.paw.lab1;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import ro.ubm.paw.lab1.notificari.NotificationService;

@Component
public class StartupRunner implements CommandLineRunner {

    private final ApplicationContext context;

    public StartupRunner(ApplicationContext context) {
        this.context = context;
    }

    @Override
    public void run(String... args) {
        // Afișează toate bean-urile de tip NotificationService găsite în container
        context.getBeansOfType(NotificationService.class)
                .forEach((nume, bean) -> System.out.println("Bean: " + nume));

        // Cerem de două ori bean-ul VisitCounter din context
        VisitCounter a = context.getBean(VisitCounter.class);
        VisitCounter b = context.getBean(VisitCounter.class);

        // Verificăm dacă referințele indică spre aceeași instanță de memorie
        System.out.println("Aceeasi instanta? " + (a == b));
    }
}