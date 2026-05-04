package org.example.dto;

import jakarta.validation.constraints.NotNull;
import org.example.model.TeamRole;

public class TeamMemberDto {

    @NotNull(message = "Выберите конструктора")
    private Long constructorId;

    @NotNull(message = "Выберите роль в команде")
    private TeamRole teamRole;

    public Long getConstructorId() {
        return constructorId;
    }

    public void setConstructorId(Long constructorId) {
        this.constructorId = constructorId;
    }

    public TeamRole getTeamRole() {
        return teamRole;
    }

    public void setTeamRole(TeamRole teamRole) {
        this.teamRole = teamRole;
    }
}
