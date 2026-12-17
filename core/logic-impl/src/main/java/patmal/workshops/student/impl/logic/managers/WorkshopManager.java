package patmal.workshops.student.impl.logic.managers;

import patmal.workshops.student.impl.logic.repository.RepositoryManager;

import java.util.List;
import java.util.ArrayList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import patmal.workshops.api.model.Workshop;
import patmal.workshops.student.impl.model.InstructorImpl;
import patmal.workshops.student.impl.model.WorkshopImpl;
import patmal.workshops.api.model.Team;
import patmal.workshops.api.model.Student;
import patmal.workshops.api.model.Instructor;
import patmal.workshops.student.impl.logic.validation.ValidationUtils;

@Component 
public class WorkshopManager {

    private final RepositoryManager repositoryManager;
    private static final Logger LOG = LogManager.getLogger(WorkshopManager.class);

    @Autowired 
    public WorkshopManager(RepositoryManager repositoryManager) {
        this.repositoryManager = repositoryManager;
    }

    // Workshop repository methods
    public Workshop getWorkshop(int id) {
        return repositoryManager.getWorkshop(id);
    }

    public List<Workshop> getWorkshops() {
        return repositoryManager.getWorkshops();
    }

    public Workshop createWorkshop(String name, String description) {
        int id = repositoryManager.nextWorkshopId();
        Workshop workshop = new WorkshopImpl(id, name, description);
        repositoryManager.saveWorkshop(workshop);
        LOG.info("Saved workshop: id={}, name={}", id, name);
        return workshop;
    }

    public List<Student> getStudentsOfWorkshop(int workshopId) {
        Workshop workshop = repositoryManager.getWorkshop(workshopId);
        if (workshop == null) {
            throw ValidationUtils.reject("Workshop not found: " + workshopId);
        }
        List<Student> students = new ArrayList<>();
        for (Team team : repositoryManager.getTeams()) {
            if (team.getWorkshop().equals(workshop)) {
                students.addAll(team.getStudents());
            }
        }
        return students;
    }
  
    public void associateWorkshopWithInstructor(Instructor instructor, Workshop workshop){
         if (instructor == null || workshop == null) {
            throw ValidationUtils.reject("Instructor and Workshop cannot be null");
        }
        if (repositoryManager.getInstructor(instructor.getId()) != instructor) {
            throw ValidationUtils.reject("Instructor does not exist in the system: " + instructor.getId());
        }
        if (repositoryManager.getWorkshop(workshop.getId()) != workshop) {
            throw ValidationUtils.reject("Workshop does not exist in the system: " + workshop.getId());
        }
        if (workshop.getInstructor() == instructor) {
            return;
        } else if (workshop.getInstructor() != null) {
            Instructor oldInstructor = workshop.getInstructor();
            ((InstructorImpl) oldInstructor).removeWorkshop(workshop);
        }

        ((WorkshopImpl) workshop).setInstructor(instructor);
        ((InstructorImpl) instructor).addWorkshop(workshop);
        LOG.info("Workshop {} associated with instructor {}", workshop.getId(), instructor.getId());
    }


}
