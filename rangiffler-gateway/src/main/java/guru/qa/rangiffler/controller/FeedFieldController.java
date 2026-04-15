package guru.qa.rangiffler.controller;

import guru.qa.rangiffler.service.PhotoService;
import org.springframework.data.domain.Slice;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
public class FeedFieldController {

    private final PhotoService photoService;

    public FeedFieldController(PhotoService photoService) {
        this.photoService = photoService;
    }

    @SchemaMapping(typeName = "Feed", field = "photos")
    public Slice<PhotoGql> photos(FeedGql feed,
                                  @Argument Integer page,
                                  @Argument Integer size) {
        return photoService.feedPhotos(feed.username(), feed.withFriends(), page(page), size(size));
    }

    @SchemaMapping(typeName = "Feed", field = "stat")
    public List<StatGql> stat(FeedGql feed) {
        return photoService.feedStats(feed.username(), feed.withFriends());
    }

    private int page(Integer value) {
        return value == null ? 0 : value;
    }

    private int size(Integer value) {
        return value == null ? 10 : value;
    }
}
