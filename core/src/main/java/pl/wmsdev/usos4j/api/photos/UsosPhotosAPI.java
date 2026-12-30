package pl.wmsdev.usos4j.api.photos;

import lombok.SneakyThrows;
import com.github.scribejava.core.oauth.OAuth10aService;
import pl.wmsdev.usos4j.client.ScribeOAuthRequestFactory;
import pl.wmsdev.usos4j.client.UsosUserAPIDefinition;
import pl.wmsdev.usos4j.docs.Beta;
import pl.wmsdev.usos4j.model.auth.UsosAccessToken;
import pl.wmsdev.usos4j.model.photos.UsosPhotosCanSeePhoto;
import pl.wmsdev.usos4j.model.photos.UsosPhotosMyPhotoVisibility;

import java.io.File;
import java.nio.file.Files;
import java.util.List;
import java.util.Map;

public class UsosPhotosAPI extends UsosUserAPIDefinition implements UsosPhotosServerAPI {
    public UsosPhotosAPI(OAuth10aService oAuthService, ScribeOAuthRequestFactory requestFactory, UsosAccessToken accessToken) {
        super(oAuthService, requestFactory, accessToken);
    }

    @Beta
    public UsosPhotosCanSeePhoto canSeePhoto() {
        return requestWithAccessToken(requestFactory.get("services/photos/can_see_photo", Map.of("fields",
                List.of("can_see_photo", "errors"))), UsosPhotosCanSeePhoto.class);
    }

    @Beta
    public UsosPhotosCanSeePhoto canSeePhoto(String userId) {
        return requestWithOptionalAccessToken(requestFactory.get("services/photos/can_see_photo", Map.of("fields",
                List.of("can_see_photo", "errors"), "user_id", List.of(userId))), UsosPhotosCanSeePhoto.class);
    }

    @Beta
    public File photo() {
        return toFile(requestBytesWithAccessToken(requestFactory.get("services/photos/photo")));
    }

    @Beta
    public File photo(String userId) {
        return toFile(requestBytesWithOptionalAccessToken(requestFactory.get("services/photos/photo", Map.of("user_id", List.of(userId)))));
    }

    @Beta
    public File photo(Boolean blankPhoto) {
        return toFile(requestBytesWithAccessToken(requestFactory.get("services/photos/photo",
                Map.of("blank_photo", List.of(String.valueOf(blankPhoto))))));
    }

    @Beta
    public File photo(String userId, Boolean blankPhoto) {
        return toFile(requestBytesWithOptionalAccessToken(requestFactory.get("services/photos/photo",
                Map.of("blank_photo", List.of(String.valueOf(blankPhoto)), "user_id", List.of(userId)))));
    }

    @SneakyThrows
    private File toFile(byte[] jpeg) {
        return Files.write(Files.createTempFile("usos-photo-", ".jpg"), jpeg).toFile();
    }

    public UsosPhotosMyPhotoVisibility myPhotoVisibility() {
        return requestWithAccessToken(requestFactory.get("services/photos/my_photo_visibility", Map.of("fields",
                List.of("desc_for_user"))), UsosPhotosMyPhotoVisibility.class);
    }
}
