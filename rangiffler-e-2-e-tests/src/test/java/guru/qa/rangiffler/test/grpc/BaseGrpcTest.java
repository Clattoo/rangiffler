package guru.qa.rangiffler.test.grpc;

import guru.qa.rangiffler.config.Config;
import guru.qa.rangiffler.grpc.RangifflerGeoServiceGrpc;
import guru.qa.rangiffler.grpc.RangifflerPhotoServiceGrpc;
import guru.qa.rangiffler.grpc.RangifflerUserdataServiceGrpc;
import guru.qa.rangiffler.jupiter.annotation.meta.GrpcTest;
import guru.qa.rangiffler.utils.GrpcConsoleInterceptor;
import io.grpc.Channel;
import io.grpc.ManagedChannelBuilder;

@GrpcTest
public class BaseGrpcTest {

    protected static final Config CFG = Config.getInstance();

    protected static final Channel geoChannel = ManagedChannelBuilder
            .forAddress(CFG.geoGrpcAddress(), CFG.geoGrpcPort())
            .intercept(new GrpcConsoleInterceptor())
            .usePlaintext()
            .build();

    protected static final RangifflerGeoServiceGrpc.RangifflerGeoServiceBlockingStub geoBlockingStub =
            RangifflerGeoServiceGrpc.newBlockingStub(geoChannel);

    protected static final Channel userdataChannel = ManagedChannelBuilder
            .forAddress(CFG.userdataGrpcAddress(), CFG.userdataGrpcPort())
            .intercept(new GrpcConsoleInterceptor())
            .usePlaintext()
            .build();

    protected static final RangifflerUserdataServiceGrpc.RangifflerUserdataServiceBlockingStub userdataBlockingStub =
            RangifflerUserdataServiceGrpc.newBlockingStub(userdataChannel);

    protected static final Channel photoChannel = ManagedChannelBuilder
            .forAddress(CFG.photoGrpcAddress(), CFG.photoGrpcPort())
            .intercept(new GrpcConsoleInterceptor())
            .usePlaintext()
            .build();

    protected static final RangifflerPhotoServiceGrpc.RangifflerPhotoServiceBlockingStub photoBlockingStub =
            RangifflerPhotoServiceGrpc.newBlockingStub(photoChannel);
}