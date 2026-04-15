//package guru.qa.rangiffler.model;
//
//import guru.qa.rangiffler.data.PhotoEntity;
//import guru.qa.rangiffler.util.ByteAsString;
//import java.util.Date;
//import java.util.UUID;
//
//public record PhotoJson(
//        UUID id,
//        UUID userId,
//        String country,
//        String description,
//        String photo,
//        Date createdDate
//) {
//
//    public static PhotoJson fromEntity(PhotoEntity entity) {
//        return new PhotoJson(
//                entity.getId(),
//                entity.getUserId(),
//                entity.getCountry(),
//                entity.getDescription(),
//                new ByteAsString(entity.getPhoto()).string(),
//                entity.getCreatedDate()
//        );
//    }
//}
