package patmal.workshops.student.impl.logic.repository;
import java.util.List;

import patmal.workshops.api.model.Student;
import patmal.workshops.api.model.Instructor;
import patmal.workshops.api.model.Team;
import patmal.workshops.api.model.Workshop;

public interface RepositoryManager {

    // Student repository methods
     Student getStudent(String id);
     List<Student> getStudents();
     void saveStudent(Student student);
     boolean studentExists(String id);

     // Instructor repository methods
     Instructor getInstructor(String id);
     List<Instructor> getInstructors();
     boolean instructorExists(String id);
     void saveInstructor(Instructor instructor);

     // Workshop repository methods
     Workshop getWorkshop(Integer id);
     List<Workshop> getWorkshops();
     void saveWorkshop(Workshop workshop);

     // Team repository methods
     Team getTeam(Integer id);
     List<Team> getTeams();  
     void saveTeam(Team team);

     // ID generation methods
     int nextWorkshopId();
     int nextTeamId();
       




}
