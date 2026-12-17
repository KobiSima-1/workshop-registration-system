package patmal.workshops.student.impl;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import patmal.workshops.student.impl.logic.SpringConfig;
import patmal.workshops.api.logic.WorkshopSystem;

public final class WorkshopSystemFactory {

    public static WorkshopSystem create() {
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(SpringConfig.class);
        return context.getBean(WorkshopSystem.class);
    }

}
