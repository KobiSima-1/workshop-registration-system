package patmal.workshops.student.impl.app;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import patmal.workshops.api.logic.WorkshopSystem;
import patmal.workshops.api.model.Instructor;
import patmal.workshops.api.model.Student;
import patmal.workshops.api.model.Workshop;
import patmal.workshops.student.impl.logic.SpringConfig;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;

/**
 * workshop-cli: fills a WorkshopSystem with demo data and exports it to
 * instructors.json, students.json and teams.json in the current folder.
 */
public class Main {

    private static final Logger LOG = LogManager.getLogger(Main.class);
    private static final String DEMO_CSV_RESOURCE = "/students.csv";

    public static void main(String[] args) {
        LOG.info("workshop-cli started");

        // Start the Spring container
        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(SpringConfig.class)) {

            // Retrieve the Spring-managed WorkshopSystem bean
            WorkshopSystem system = context.getBean(WorkshopSystem.class);

            LOG.info("Spring container initialized successfully");

            // Instructors and workshops
            Instructor dana = system.createInstructor(
                    "i1", "Dana Levi", "dana.levi@univ.edu");

            system.createInstructor(
                    "i2", "Yossi Mizrahi", "yossi.mizrahi@univ.edu");

            Workshop java = system.createWorkshop(
                    "Java Workshop", "Core Java and Maven");

            Workshop web = system.createWorkshop(
                    "Web Workshop", "HTTP, servlets and REST");

            system.associateWorkshopWithInstructor(dana, java);
            system.associateWorkshopWithInstructor(dana, web);

            // Import students
            List<Student> students = importStudents(system, args);

            if (students.size() < 4) {
                throw new IllegalStateException(
                        "At least 4 students are needed for the demo, found "
                                + students.size());
            }

            // Create teams
            system.createTeam("Alpha", java,
                    List.of(students.get(0).getId(),
                            students.get(1).getId(),
                            students.get(2).getId() ));

            system.createTeam("Beta", web,
                    List.of(students.get(3).getId()));

            LOG.info("{} students are free",
                    system.getFreeStudents().size());

            // Export JSON files
            File instructorsFile = new File("instructors.json");
            File studentsFile = new File("students.json");
            File teamsFile = new File("teams.json");

            system.exportInstructorsDataToJson(instructorsFile);
            system.exportStudentsDataToJson(studentsFile);
            system.exportTeamsDataToJson(teamsFile);

            LOG.info("JSON files written to {}",
                    instructorsFile.getAbsoluteFile().getParent());
        }

        LOG.info("Spring container closed");
        LOG.info("workshop-cli finished");
    }

    private static List<Student> importStudents(
            WorkshopSystem system, String[] args) {

        if (args.length > 0) {
            File csv = new File(args[0]);
            LOG.info("Reading students from {}", csv.getAbsolutePath());
            return system.importStudentDataFromFile(csv);
        }

        // Copy the bundled CSV resource to a temporary file
        LOG.info("No CSV file given, reading the demo students from the jar ({})",
                DEMO_CSV_RESOURCE);

        try (InputStream in =
                     Main.class.getResourceAsStream(DEMO_CSV_RESOURCE)) {

            if (in == null) {
                throw new IllegalStateException(
                        "Resource not found: " + DEMO_CSV_RESOURCE);
            }

            Path temp = Files.createTempFile("students", ".csv");

            try {
                Files.copy(in, temp, StandardCopyOption.REPLACE_EXISTING);
                return system.importStudentDataFromFile(temp.toFile());
            } finally {
                Files.deleteIfExists(temp);
            }

        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}