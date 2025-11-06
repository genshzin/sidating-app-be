package io.nasha.sidating_app_be.restservice;

import io.nasha.sidating_app_be.model.Role;

import java.util.List;

public interface RoleRestService {
    List<Role> getAllRoles();
    Role getRoleByRoleName(String name);
}
