package cm.lightway.gateway.users;

import cm.lightway.gateway.common.CallerToken;
import cm.lightway.gateway.users.UsersModels.User;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/users")
public class ProfilePhotoController {

    private final RestClient users;

    public ProfilePhotoController(@Qualifier("usersRestClient") RestClient users) {
        this.users = users;
    }

    @PutMapping(path = "/me/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("isAuthenticated()")
    public User upload(@RequestPart("file") MultipartFile file) throws IOException {
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", new ByteArrayResource(file.getBytes()) {
            @Override
            public String getFilename() {
                return file.getOriginalFilename() == null ? "photo" : file.getOriginalFilename();
            }
        });
        return users.put()
                .uri("/users/me/photo")
                .header("Authorization", CallerToken.bearer())
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(body)
                .retrieve()
                .body(User.class);
    }

    @GetMapping("/me/photo")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<byte[]> myPhoto() {
        return fetchPhoto("/users/me/photo");
    }

    @GetMapping("/{id}/photo")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<byte[]> photo(@PathVariable String id) {
        return fetchPhoto("/users/" + id + "/photo");
    }

    @DeleteMapping("/me/photo")
    @PreAuthorize("isAuthenticated()")
    public User delete() {
        return users.delete()
                .uri("/users/me/photo")
                .header("Authorization", CallerToken.bearer())
                .retrieve()
                .body(User.class);
    }

    private ResponseEntity<byte[]> fetchPhoto(String uri) {
        ResponseEntity<byte[]> upstream = users.get()
                .uri(uri)
                .header("Authorization", CallerToken.bearer())
                .retrieve()
                .toEntity(byte[].class);
        MediaType contentType = upstream.getHeaders().getContentType();
        return ResponseEntity.ok()
                .contentType(contentType == null ? MediaType.APPLICATION_OCTET_STREAM : contentType)
                .cacheControl(CacheControl.noStore())
                .body(upstream.getBody());
    }
}
