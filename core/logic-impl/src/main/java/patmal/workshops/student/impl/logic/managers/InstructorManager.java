package patmal.workshops.student.impl.logic.managers;

import patmal.workshops.student.impl.logic.repository.RepositoryManager;

import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import patmal.workshops.api.model.Instructor;
import patmal.workshops.api.model.Student;
import patmal.workshops.api.model.Team;
import patmal.workshops.student.impl.model.InstructorImpl;
import patmal.workshops.student.impl.logic.validation.ValidationUtils;

@Component 
public class InstructorManager {

    private final RepositoryManager repositoryManager;
    private static final Logger LOG = LogManager.getLogger(InstructorManager.class);

    @Autowired 
    public InstructorManager(RepositoryManager repositoryManager) {
        this.repositoryManager = repositoryManager;
    }

    // Instructor repository methods
    public Instructor getInstructor(String id) {
        return repositoryManager.getInstructor(id);
    }

    public List<Instructor> getInstructors() {
        return repositoryManager.getInstructors();
    }

    public Instructor createInstructor(String id, String name, String email) {
        if (repositoryManager.instructorExists(id)) {
            throw ValidationUtils.reject("Instructor id already exists: " + id);
        }
        ValidationUtils.validateEmail(email);
        Instructor instructor = new InstructorImpl(id, name, email);
        repositoryManager.saveInstructor(instructor);
        LOG.info("Saved instructor: id={}, name={}", id, name);
        return instructor;
    }

    public List<Student> getStudentsOfInstructor(String instructorId) {
        Instructor instructor = repositoryManager.getInstructor(instructorId);
        if (instructor == null) {
            throw ValidationUtils.reject("Instructor not found: " + instructorId);
        }
        List<Student> students = new java.util.ArrayList<>();
        for (Team team : repositoryManager.getTeams()) {
            if (team.getWorkshop().getInstructor().equals(instructor) ) {
                students.addAll(team.getStudents());      
            }
        }
        return students;
    }

}
    
