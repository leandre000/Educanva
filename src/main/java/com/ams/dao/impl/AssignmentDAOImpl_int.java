package com.ams.dao.impl;

import com.ams.model.Assignment;
import com.ams.model.ClassRoom;

import java.util.List;

public interface AssignmentDAOImpl_int {
    List<Assignment> findByClassRoom(ClassRoom classRoom);
}
