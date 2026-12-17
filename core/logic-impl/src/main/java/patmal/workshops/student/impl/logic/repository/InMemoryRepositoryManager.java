package patmal.workshops.student.impl.logic.repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import patmal.workshops.api.model.Student;
import patmal.workshops.api.model.Instructor;
import patmal.workshops.api.model.Team;
import patmal.workshops.api.model.Workshop;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import jakarta.annotation.PreDestroy;

@Repository
public class InMemoryRepositoryManager implements RepositoryManager {

    private static final Logger LOG = LogManager.getLogger(InMemoryRepositoryManager.class);

    // LinkedHashMap keeps the creation order (needed for the JSON exports)
    private final Map<String, Student> students;
    private final Map<Integer, Workshop> workshops;
    private final Map<String, Instructor> instructors;
    private final Map<Integer, Team> teams;
    private int nextWorkshopId;
    private int nextTeamId;

    public InMemoryRepositoryManager() {
        students = new LinkedHashMap<>();
        workshops = new LinkedHashMap<>();
        instructors = new LinkedHashMap<>();
        teams = new LinkedHashMap<>();
        nextWorkshopId = 1;
        nextTeamId = 1;
    }

    // Shutdown hook to log the repository state when the application is shutting down
    @PreDestroy
    public void onShutdown() {
        LOG.info("Shutting down repository - Students: {}, Teams: {}, Workshops: {}",
                students.size(), teams.size(), workshops.size());
    }

    // Student repository methods
    @Override
    public Student getStudent(String id) {
        return students.get(id);
    }

    @Override
    public List<Student> getStudents() {
        return new ArrayList<>(students.values());
    }

    @Override
    public void saveStudent(Student student) {
        students.put(student.getId(), student);
    }

    @Override
    public boolean studentExists(String id) {
        return students.containsKey(id);
    }

    // Instructor repository methods
    @Override
    public Instructor getInstructor(String id) {
        return instructors.get(id);
    }

    @Override
    public List<Instructor> getInstructors() {
        return new ArrayList<>(instructors.values());
    }

    @Override
    public boolean instructorExists(String id) {
        return instructors.containsKey(id);
    }

    @Override
    public void saveInstructor(Instructor instructor) {
        instructors.put(instructor.getId(), instructor);
    }

    // Workshop repository methods
    @Override
    public Workshop getWorkshop(Integer id) {
        return workshops.get(id);
    }

    @Override
    public List<Workshop> getWorkshops() {
        return new ArrayList<>(workshops.values());
    }

    @Override
    public void saveWorkshop(Workshop workshop) {
        workshops.put(workshop.getId(), workshop);
    }

    // Team repository methods
    @Override
    public Team getTeam(Integer id) {
        return teams.get(id);
    }

    @Override
    public List<Team> getTeams() {
        return new ArrayList<>(teams.values());
    }

    @Override
    public void saveTeam(Team team) {
        teams.put(team.getId(), team);
    }

    // ID generation methods
    @Override
    public int nextWorkshopId() {
        return nextWorkshopId++;
    }

    @Override
    public int nextTeamId() {
        return nextTeamId++;
    }

}
