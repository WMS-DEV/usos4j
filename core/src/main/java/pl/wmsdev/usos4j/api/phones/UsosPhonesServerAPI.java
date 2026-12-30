package pl.wmsdev.usos4j.api.phones;

import pl.wmsdev.usos4j.model.phones.UsosPhonesPhoneNumber;
import pl.wmsdev.usos4j.model.phones.UsosPhonesPhoneType;

public interface UsosPhonesServerAPI {
    UsosPhonesPhoneType phoneType(String id);

    default UsosPhonesPhoneNumber phoneNumber(String phoneId) {
        throw new UnsupportedOperationException();
    }
}
