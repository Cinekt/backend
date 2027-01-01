package com.jacobo.cinekt.iam.application.acl;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.jacobo.cinekt.iam.infrastructure.authorization.sfs.model.UserDetailsImpl;
import com.jacobo.cinekt.iam.interfaces.acl.IamContextFacade;
import com.jacobo.cinekt.shared.domain.model.exceptions.AuthenticationFailedException;

@Service
public class IamContextFacadeImpl implements IamContextFacade {

    @Override
    public Long getCurrentUserId() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserDetailsImpl user) {
            return user.getId();
        }
        throw new AuthenticationFailedException("An authenticated user is required");
    }
}
