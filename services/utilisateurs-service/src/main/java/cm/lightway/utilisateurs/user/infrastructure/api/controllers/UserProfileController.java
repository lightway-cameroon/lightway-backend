package cm.lightway.utilisateurs.user.infrastructure.api.controllers;

import cm.lightway.utilisateurs.shared.infrastructure.security.CurrentUserAccessor;
import cm.lightway.utilisateurs.shared.infrastructure.web.RequestContext;
import cm.lightway.utilisateurs.shared.domain.exception.DomainValidationException;
import cm.lightway.utilisateurs.user.application.usecases.commands.deleteprofilephoto.DeleteProfilePhoto;
import cm.lightway.utilisateurs.user.application.usecases.commands.deleteprofilephoto.DeleteProfilePhotoInput;
import cm.lightway.utilisateurs.user.application.usecases.commands.updateprofile.UpdateProfile;
import cm.lightway.utilisateurs.user.application.usecases.commands.updateprofile.UpdateProfileInput;
import cm.lightway.utilisateurs.user.application.usecases.commands.uploadprofilephoto.UploadProfilePhoto;
import cm.lightway.utilisateurs.user.application.usecases.commands.uploadprofilephoto.UploadProfilePhotoInput;
import cm.lightway.utilisateurs.user.application.usecases.queries.getprofile.GetProfile;
import cm.lightway.utilisateurs.user.application.usecases.queries.getprofile.GetProfileInput;
import cm.lightway.utilisateurs.user.application.usecases.queries.getprofilephoto.GetProfilePhoto;
import cm.lightway.utilisateurs.user.application.usecases.queries.getprofilephoto.GetProfilePhotoInput;
import cm.lightway.utilisateurs.user.infrastructure.api.requests.UpdateProfileRequest;
import cm.lightway.utilisateurs.user.infrastructure.api.responses.UserResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/users")
@CrossOrigin(origins = "http://localhost:4200")
public class UserProfileController {

    private final GetProfile getProfile;
    private final UpdateProfile updateProfile;
    private final UploadProfilePhoto uploadProfilePhoto;
    private final DeleteProfilePhoto deleteProfilePhoto;
    private final GetProfilePhoto getProfilePhoto;
    private final CurrentUserAccessor currentUser;

    public UserProfileController(
            GetProfile getProfile,
            UpdateProfile updateProfile,
            UploadProfilePhoto uploadProfilePhoto,
            DeleteProfilePhoto deleteProfilePhoto,
            GetProfilePhoto getProfilePhoto,
            CurrentUserAccessor currentUser
    ) {
        this.getProfile = getProfile;
        this.updateProfile = updateProfile;
        this.uploadProfilePhoto = uploadProfilePhoto;
        this.deleteProfilePhoto = deleteProfilePhoto;
        this.getProfilePhoto = getProfilePhoto;
        this.currentUser = currentUser;
    }

    @GetMapping("/me")
    @Transactional(readOnly = true)
    public UserResponse me() {
        var caller = currentUser.require();
        return UserResponse.from(getProfile.execute(new GetProfileInput(caller.id())).user());
    }

    @PatchMapping("/me")
    @Transactional
    public UserResponse update(@Valid @RequestBody UpdateProfileRequest body, HttpServletRequest request) {
        var caller = currentUser.require();
        var output = updateProfile.execute(new UpdateProfileInput(
                caller.id(),
                body.name(),
                body.phone(),
                RequestContext.correlationId(request),
                RequestContext.clientIp(request)
        ));
        return UserResponse.from(output.user());
    }

    @PutMapping(path = "/me/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Transactional
    public UserResponse uploadPhoto(@RequestPart("file") MultipartFile file, HttpServletRequest request) {
        var caller = currentUser.require();
        var output = uploadProfilePhoto.execute(new UploadProfilePhotoInput(
                caller.id(),
                readPhoto(file),
                RequestContext.correlationId(request),
                RequestContext.clientIp(request)
        ));
        return UserResponse.from(output.user());
    }

    @GetMapping("/me/photo")
    @Transactional(readOnly = true)
    public ResponseEntity<byte[]> myPhoto() {
        var caller = currentUser.require();
        return photoResponse(caller.id(), caller.id());
    }

    @GetMapping("/{id}/photo")
    @Transactional(readOnly = true)
    public ResponseEntity<byte[]> photo(@PathVariable UUID id) {
        var caller = currentUser.require();
        return photoResponse(caller.id(), id);
    }

    @DeleteMapping("/me/photo")
    @Transactional
    public UserResponse deletePhoto(HttpServletRequest request) {
        var caller = currentUser.require();
        var output = deleteProfilePhoto.execute(new DeleteProfilePhotoInput(
                caller.id(),
                RequestContext.correlationId(request),
                RequestContext.clientIp(request)
        ));
        return UserResponse.from(output.user());
    }

    private ResponseEntity<byte[]> photoResponse(UUID requesterId, UUID userId) {
        var photo = getProfilePhoto.execute(new GetProfilePhotoInput(requesterId, userId));
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(photo.contentType()))
                .cacheControl(CacheControl.noStore())
                .body(photo.content());
    }

    private static byte[] readPhoto(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new DomainValidationException("La photo de profil est obligatoire");
        }
        try {
            return file.getBytes();
        } catch (IOException exception) {
            throw new DomainValidationException("La photo de profil est illisible");
        }
    }
}
