package patmal.workshops.student.impl.logic.managers;

import patmal.workshops.student.impl.logic.repository.RepositoryManager;

import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import patmal.workshops.api.model.Student;
import patmal.workshops.student.impl.model.StudentImpl;
import patmal.workshops.student.impl.logic.validation.ValidationUtils;

import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;

@Component 
public class StudentManager {

    private final RepositoryManager repositoryManager;
  
    private static final Logger LOG = LogManager.getLogger(StudentManager.class);

    @Autowired 
    public StudentManager(RepositoryManager repositoryManager) {
        this.repositoryManager = repositoryManager;
    }

    // Student repository methods
    public Student getStudent(String id) {
        return repositoryManager.getStudent(id);
    }

    public List<Student> getStudents() {
        return repositoryManager.getStudents();
    }

    public Student createStudent(String id, String name, String email) {
       if (repositoryManager.studentExists(id)) {
            throw ValidationUtils.reject("Student id already exists: " + id);
        }
        ValidationUtils.validateEmail(email);
        Student student = new StudentImpl(id, name, email);
        repositoryManager.saveStudent(student);
        LOG.info("Saved student: id={}, name={}", id, name);
        return student; 
    }

    public List<Student> getFreeStudents() {
        List<Student> allStudents = repositoryManager.getStudents();
        List<Student> freeStudents = new java.util.ArrayList<>();
        for (Student student : allStudents) {
            if (student.getTeamName() == null) {
                freeStudents.add(student);
            }
        }
        return freeStudents;
    }


}
