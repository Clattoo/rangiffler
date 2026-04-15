//package guru.qa.rangiffler.test.grpc;
//
//
//import guru.qa.rangiffler.config.Config;
//import guru.qa.rangiffler.jupiter.annotation.meta.GrpcTest;
//import guru.qa.rangiffler.utils.GrpcConsoleInterceptor;
//import io.grpc.Channel;
//import io.grpc.ManagedChannelBuilder;
//
//@GrpcTest
//public class BaseGrpcTest {
//
//    protected static final Config CFG = Config.getInstance();
//
//    protected static final Channel channel = ManagedChannelBuilder
//            .forAddress(CFG.currencyGrpcAddress(), CFG.currencyGrpcPort())
//            .intercept(new GrpcConsoleInterceptor())
//            .usePlaintext()
//            .build();
//
//    protected static final NifflerCurrencyServiceGrpc.NifflerCurrencyServiceBlockingStub blockingStub
//            = NifflerCurrencyServiceGrpc.newBlockingStub(channel);
//
//    protected static final Channel userdataChannel = ManagedChannelBuilder
//            .forAddress(CFG.userdataGrpcAddress(), CFG.userdataGrpcPort())
//            .intercept(new GrpcConsoleInterceptor())
//            .usePlaintext()
//            .build();
//
//
//    protected static final NifflerUserdataServiceGrpc.NifflerUserdataServiceBlockingStub userdataServiceBlockingStub
//            = NifflerUserdataServiceGrpc.newBlockingStub(userdataChannel);
//}
