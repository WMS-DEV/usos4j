package pl.wmsdev.usos4j.api.photos;

import pl.wmsdev.usos4j.model.photos.UsosPhotosCanSeePhoto;

public interface UsosPhotosServerAPI {

    UsosPhotosCanSeePhoto canSeePhoto(String userId);

    String photo(String userId);

    String photo(String userId, Boolean blankPhoto);
}
