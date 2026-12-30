package pl.wmsdev.usos4j.api.photos;

import pl.wmsdev.usos4j.model.photos.UsosPhotosCanSeePhoto;

import java.io.File;

public interface UsosPhotosServerAPI {

    UsosPhotosCanSeePhoto canSeePhoto(String userId);

    File photo(String userId);

    File photo(String userId, Boolean blankPhoto);
}
