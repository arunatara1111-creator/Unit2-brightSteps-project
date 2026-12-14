package com.Unit2.brightsteps_backend.security;

import com.Unit2.brightsteps_backend.models.Role;
import com.Unit2.brightsteps_backend.models.UserAccount;
import com.Unit2.brightsteps_backend.repositories.ChildRepository;
import com.Unit2.brightsteps_backend.repositories.TaskRepository;
import com.Unit2.brightsteps_backend.repositories.UserAccountRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("ownershipService")
@Transactional(readOnly = true)
public class OwnershipService {

    private final UserAccountRepository userAccountRepository;
    private final ChildRepository childRepository;
    private final TaskRepository taskRepository;

    public OwnershipService(
            UserAccountRepository userAccountRepository,
            ChildRepository childRepository,
            TaskRepository taskRepository) {

        this.userAccountRepository = userAccountRepository;
        this.childRepository = childRepository;
        this.taskRepository = taskRepository;
    }

    public boolean canAccessChild(String email, Long childId) {

        UserAccount account = userAccountRepository
                .findByEmail(email)
                .orElse(null);

        if (account == null) {
            return false;
        }

        return childRepository.findById(childId)
                .map(child -> {

                    if (account.getRole() == Role.CHILD) {
                        return account.getProfileId()
                                .equals(child.getId());
                    }

                    if (account.getRole() == Role.PARENT) {
                        return account.getProfileId()
                                .equals(child.getParent().getId());
                    }

                    return false;
                })
                .orElse(false);
    }

    public boolean canAccessTask(String email, Long taskId) {

        return taskRepository.findById(taskId)
                .map(task -> task.getChild() != null
                        && canAccessChild(
                        email,
                        task.getChild().getId()))
                .orElse(false);
    }

    public boolean isParentOwner(String email, Long parentId) {

        return userAccountRepository.findByEmail(email)
                .map(account ->
                        account.getRole() == Role.PARENT
                                && account.getProfileId().equals(parentId))
                .orElse(false);
    }
}