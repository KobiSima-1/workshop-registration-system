package patmal.workshops.student.impl.logic;

import patmal.workshops.api.logic.WorkshopSystem;
import patmal.workshops.api.model.Instructor;
import patmal.workshops.api.model.Student;
import patmal.workshops.api.model.Team;
import patmal.workshops.api.model.Workshop;

import patmal.workshops.student.impl.logic.managers.StudentManager;
import patmal.workshops.student.impl.logic.managers.InstructorManager;
import patmal.workshops.student.impl.logic.managers.WorkshopManager;
import patmal.workshops.student.impl.logic.managers.TeamManager;
import patmal.workshops.student.impl.logic.managers.JsonExporter;
import patmal.workshops.student.impl.logic.managers.CsvStudentImporter;

import java.io.File;
import java.util.List;

import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;


@Component
public class WorkshopSystemImpl implements WorkshopSystem {


    private final StudentManager studentManager;
    private final InstructorManager instructorManager;
    private final WorkshopManager workshopManager;
    private final TeamManager teamManager;
    private final JsonExporter jsonExporter;
    private final CsvStudentImporter csvImporter;

    @Autowired 
   public WorkshopSystemImpl(
        StudentManager studentManager,
        InstructorManager instructorManager,
        WorkshopManager workshopManager,
        TeamManager teamManager,
        JsonExporter jsonExporter,
        CsvStudentImporter csvImporter) {

        this.studentManager = studentManager;
        this.instructorManager = instructorManager;
        this.workshopManager = workshopManager;
        this.teamManager = teamManager;
        this.jsonExporter = jsonExporter;
        this.csvImporter = csvImporter;
    }

     // ---------- Students ----------

    @Override
    public Student createStudent(String id, String name, String email) {
        return studentManager.createStudent(id, name, email);
    }

    @Override
    public Student getStudent(String id) {
        return studentManager.getStudent(id);
    }

    @Override
    public List<Student> getStudents() {
        return studentManager.getStudents();
    }

    @Override
    public List<Student> getFreeStudents() {
        return studentManager.getFreeStudents();
    }

    // ---------- Instructors ----------

    @Override
    public Instructor createInstructor(String id, String name, String email) {
        return instructorManager.createInstructor(id, name, email);
    }

    @Override
    public Instructor getInstructor(String id) {
        return instructorManager.getInstructor(id);
    }

    @Override
    public List<Instructor> getInstructors() {
        return instructorManager.getInstructors();
    }

    @Override
    public List<Student> getStudentsOfInstructor(String instructorId) {
        return instructorManager.getStudentsOfInstructor(instructorId);
    }

    // ---------- Workshops ----------

    @Override
    public Workshop createWorkshop(String name, String description) {
        return workshopManager.createWorkshop(name, description);
    }

    @Override
    public Workshop getWorkshop(Integer id) {
        return workshopManager.getWorkshop(id);
    }

    @Override
    public List<Workshop> getWorkshops() {
        return workshopManager.getWorkshops();
    }

    @Override
    public List<Student> getStudentsOfWorkshop(Integer workshopId) {
        return workshopManager.getStudentsOfWorkshop(workshopId);
    }

    @Override
    public void associateWorkshopWithInstructor(
            Instructor instructor, Workshop workshop) {
        workshopManager.associateWorkshopWithInstructor(instructor, workshop);
    }

    // ---------- Teams ----------

    @Override
    public Team createTeam(String name, Workshop workshop,
                           List<String> members) {
        return teamManager.createTeam(name, workshop, members);
    }

    @Override
    public Team getTeam(Integer id) {
        return teamManager.getTeam(id);
    }

    @Override
    public List<Team> getTeams() {
        return teamManager.getTeams();
    }

    // ---------- Export ----------

    @Override
    public void exportInstructorsDataToJson(File targetFileName) {
        jsonExporter.exportInstructors(targetFileName);
    }

    @Override
    public void exportStudentsDataToJson(File targetFileName) {
        jsonExporter.exportStudents(targetFileName);
    }

    @Override
    public void exportTeamsDataToJson(File targetFileName) {
        jsonExporter.exportTeams(targetFileName);
    }

    // ---------- Import ----------

    @Override
    public List<Student> importStudentDataFromFile(File source) {
        return csvImporter.importStudents(source);
    }

}
