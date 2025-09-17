package com.example.dailydocs.util;

import java.util.Arrays;
import java.util.List;

public enum Rol {

  ADMINISTRADOR(Arrays.asList(Permission.READ_ALL_DOCUMENTS,Permission.SEND_MESSAGE_ALL_USERS)),

  USER(Arrays.asList(Permission.SEND_MESSAGE));

  Rol(List<Permission> permissions) {
    this.permissions = permissions;
  }

  private List<Permission> permissions;

  public List<Permission> getPermissions() {
    return permissions;
}

  public void setPermissions(List<Permission> permissions) {
    this.permissions = permissions;
}

  


}
