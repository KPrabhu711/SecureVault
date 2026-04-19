package com.securevault.service;

import com.securevault.model.entity.Institution;
import com.securevault.model.entity.Student;
import com.securevault.model.entity.User;

public interface AuthService {

    User getCurrentUser();

    Student getCurrentStudent();

    Institution getCurrentInstitution();
}
