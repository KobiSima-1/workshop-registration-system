package patmal.workshops.student.impl.logic.managers;

import patmal.workshops.student.impl.logic.repository.RepositoryManager;

import java.util.List;
import java.util.ArrayList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import patmal.workshops.api.model.Workshop;
import patmal.workshops.api.model.Team;
import patmal.workshops.api.model.Student;
import patmal.workshops.student.impl.logic.validation.ValidationUtils;
import patmal.workshops.student.impl.model.StudentImpl;
import patmal.workshops.student.impl.model.TeamImpl;

import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;

@Component 
public class TeamManager {
    private final RepositoryManager repositoryManager;

    private static final Logger LOG = LogManager.getLogger(TeamManager.class);

    @Autowired 
    public TeamManager(RepositoryManager repositoryManager) {
        this.repositoryManager = repositoryManager;
    }

    // Team repository methods
    public Team getTeam(Integer id) {
        return repositoryManager.getTeam(id);
    }

    public List<Team> getTeams() {
        return repositoryManager.getTeams();
    }

    public Team createTeam(String name, Workshop workshop, List<String> members) {
        if (workshop == null) {
            throw ValidationUtils.reject("Workshop cannot be null");
        }
        if (repositoryManager.getWorkshop(workshop.getId()) != workshop) {
            throw ValidationUtils.reject("Workshop does not exist in the system: " + workshop.getId());
        }
        if (members == null || members.isEmpty()) {
            throw ValidationUtils.reject("Members list cannot be null or empty");
        }
        List<Student> teamMembers = new ArrayList<>();
        for (String memberId : members) {
            Student student = repositoryManager.getStudent(memberId);
            if (student == null) {
                throw ValidationUtils.reject("Student with id " + memberId + " does not exist");
            }
            if (teamMembers.contains(student)) {
                throw ValidationUtils.reject("Duplicate student id " + memberId + " in members list");
            }
            if (((StudentImpl) student).getTeam() != null) {
                throw ValidationUtils.reject("Student with id " + memberId + " is already in a team");
            }

            teamMembers.add(student);
        }
        int teamId = repositoryManager.nextTeamId();
        TeamImpl team = new TeamImpl(teamId, name, teamMembers, workshop);
        repositoryManager.saveTeam(team);
        for (Student student : teamMembers) {
            ((StudentImpl) student).setTeam(team);
        }
        LOG.info("Team created: id={}, name={}, workshop={}, members={}", team.getId(), name, workshop.getId(), members);
        return team;
    }

}
