package edu.rutmiit.demo.grpc;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 * <pre>
 * Unary RPC - один запрос → один ответ (аналог REST GET/POST)
 * </pre>
 */
@javax.annotation.Generated(
    value = "by gRPC proto compiler (version 1.66.0)",
    comments = "Source: guitar_analytics.proto")
@io.grpc.stub.annotations.GrpcGenerated
public final class GuitarAnalyticsGrpc {

  private GuitarAnalyticsGrpc() {}

  public static final java.lang.String SERVICE_NAME = "guitaranalytics.GuitarAnalytics";

  // Static method descriptors that strictly reflect the proto.
  private static volatile io.grpc.MethodDescriptor<edu.rutmiit.demo.grpc.AnalyzeGuitarRequest,
      edu.rutmiit.demo.grpc.GuitarAnalysisResponse> getAnalyzeGuitarMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "AnalyzeGuitar",
      requestType = edu.rutmiit.demo.grpc.AnalyzeGuitarRequest.class,
      responseType = edu.rutmiit.demo.grpc.GuitarAnalysisResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<edu.rutmiit.demo.grpc.AnalyzeGuitarRequest,
      edu.rutmiit.demo.grpc.GuitarAnalysisResponse> getAnalyzeGuitarMethod() {
    io.grpc.MethodDescriptor<edu.rutmiit.demo.grpc.AnalyzeGuitarRequest, edu.rutmiit.demo.grpc.GuitarAnalysisResponse> getAnalyzeGuitarMethod;
    if ((getAnalyzeGuitarMethod = GuitarAnalyticsGrpc.getAnalyzeGuitarMethod) == null) {
      synchronized (GuitarAnalyticsGrpc.class) {
        if ((getAnalyzeGuitarMethod = GuitarAnalyticsGrpc.getAnalyzeGuitarMethod) == null) {
          GuitarAnalyticsGrpc.getAnalyzeGuitarMethod = getAnalyzeGuitarMethod =
              io.grpc.MethodDescriptor.<edu.rutmiit.demo.grpc.AnalyzeGuitarRequest, edu.rutmiit.demo.grpc.GuitarAnalysisResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "AnalyzeGuitar"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  edu.rutmiit.demo.grpc.AnalyzeGuitarRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  edu.rutmiit.demo.grpc.GuitarAnalysisResponse.getDefaultInstance()))
              .setSchemaDescriptor(new GuitarAnalyticsMethodDescriptorSupplier("AnalyzeGuitar"))
              .build();
        }
      }
    }
    return getAnalyzeGuitarMethod;
  }

  /**
   * Creates a new async stub that supports all call types for the service
   */
  public static GuitarAnalyticsStub newStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<GuitarAnalyticsStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<GuitarAnalyticsStub>() {
        @java.lang.Override
        public GuitarAnalyticsStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new GuitarAnalyticsStub(channel, callOptions);
        }
      };
    return GuitarAnalyticsStub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports unary and streaming output calls on the service
   */
  public static GuitarAnalyticsBlockingStub newBlockingStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<GuitarAnalyticsBlockingStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<GuitarAnalyticsBlockingStub>() {
        @java.lang.Override
        public GuitarAnalyticsBlockingStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new GuitarAnalyticsBlockingStub(channel, callOptions);
        }
      };
    return GuitarAnalyticsBlockingStub.newStub(factory, channel);
  }

  /**
   * Creates a new ListenableFuture-style stub that supports unary calls on the service
   */
  public static GuitarAnalyticsFutureStub newFutureStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<GuitarAnalyticsFutureStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<GuitarAnalyticsFutureStub>() {
        @java.lang.Override
        public GuitarAnalyticsFutureStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new GuitarAnalyticsFutureStub(channel, callOptions);
        }
      };
    return GuitarAnalyticsFutureStub.newStub(factory, channel);
  }

  /**
   * <pre>
   * Unary RPC - один запрос → один ответ (аналог REST GET/POST)
   * </pre>
   */
  public interface AsyncService {

    /**
     * <pre>
     * Анализирует гитару и возвращает вычисленные метрики
     * </pre>
     */
    default void analyzeGuitar(edu.rutmiit.demo.grpc.AnalyzeGuitarRequest request,
        io.grpc.stub.StreamObserver<edu.rutmiit.demo.grpc.GuitarAnalysisResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getAnalyzeGuitarMethod(), responseObserver);
    }
  }

  /**
   * Base class for the server implementation of the service GuitarAnalytics.
   * <pre>
   * Unary RPC - один запрос → один ответ (аналог REST GET/POST)
   * </pre>
   */
  public static abstract class GuitarAnalyticsImplBase
      implements io.grpc.BindableService, AsyncService {

    @java.lang.Override public final io.grpc.ServerServiceDefinition bindService() {
      return GuitarAnalyticsGrpc.bindService(this);
    }
  }

  /**
   * A stub to allow clients to do asynchronous rpc calls to service GuitarAnalytics.
   * <pre>
   * Unary RPC - один запрос → один ответ (аналог REST GET/POST)
   * </pre>
   */
  public static final class GuitarAnalyticsStub
      extends io.grpc.stub.AbstractAsyncStub<GuitarAnalyticsStub> {
    private GuitarAnalyticsStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected GuitarAnalyticsStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new GuitarAnalyticsStub(channel, callOptions);
    }

    /**
     * <pre>
     * Анализирует гитару и возвращает вычисленные метрики
     * </pre>
     */
    public void analyzeGuitar(edu.rutmiit.demo.grpc.AnalyzeGuitarRequest request,
        io.grpc.stub.StreamObserver<edu.rutmiit.demo.grpc.GuitarAnalysisResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getAnalyzeGuitarMethod(), getCallOptions()), request, responseObserver);
    }
  }

  /**
   * A stub to allow clients to do synchronous rpc calls to service GuitarAnalytics.
   * <pre>
   * Unary RPC - один запрос → один ответ (аналог REST GET/POST)
   * </pre>
   */
  public static final class GuitarAnalyticsBlockingStub
      extends io.grpc.stub.AbstractBlockingStub<GuitarAnalyticsBlockingStub> {
    private GuitarAnalyticsBlockingStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected GuitarAnalyticsBlockingStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new GuitarAnalyticsBlockingStub(channel, callOptions);
    }

    /**
     * <pre>
     * Анализирует гитару и возвращает вычисленные метрики
     * </pre>
     */
    public edu.rutmiit.demo.grpc.GuitarAnalysisResponse analyzeGuitar(edu.rutmiit.demo.grpc.AnalyzeGuitarRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getAnalyzeGuitarMethod(), getCallOptions(), request);
    }
  }

  /**
   * A stub to allow clients to do ListenableFuture-style rpc calls to service GuitarAnalytics.
   * <pre>
   * Unary RPC - один запрос → один ответ (аналог REST GET/POST)
   * </pre>
   */
  public static final class GuitarAnalyticsFutureStub
      extends io.grpc.stub.AbstractFutureStub<GuitarAnalyticsFutureStub> {
    private GuitarAnalyticsFutureStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected GuitarAnalyticsFutureStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new GuitarAnalyticsFutureStub(channel, callOptions);
    }

    /**
     * <pre>
     * Анализирует гитару и возвращает вычисленные метрики
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<edu.rutmiit.demo.grpc.GuitarAnalysisResponse> analyzeGuitar(
        edu.rutmiit.demo.grpc.AnalyzeGuitarRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getAnalyzeGuitarMethod(), getCallOptions()), request);
    }
  }

  private static final int METHODID_ANALYZE_GUITAR = 0;

  private static final class MethodHandlers<Req, Resp> implements
      io.grpc.stub.ServerCalls.UnaryMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.ServerStreamingMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.ClientStreamingMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.BidiStreamingMethod<Req, Resp> {
    private final AsyncService serviceImpl;
    private final int methodId;

    MethodHandlers(AsyncService serviceImpl, int methodId) {
      this.serviceImpl = serviceImpl;
      this.methodId = methodId;
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("unchecked")
    public void invoke(Req request, io.grpc.stub.StreamObserver<Resp> responseObserver) {
      switch (methodId) {
        case METHODID_ANALYZE_GUITAR:
          serviceImpl.analyzeGuitar((edu.rutmiit.demo.grpc.AnalyzeGuitarRequest) request,
              (io.grpc.stub.StreamObserver<edu.rutmiit.demo.grpc.GuitarAnalysisResponse>) responseObserver);
          break;
        default:
          throw new AssertionError();
      }
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("unchecked")
    public io.grpc.stub.StreamObserver<Req> invoke(
        io.grpc.stub.StreamObserver<Resp> responseObserver) {
      switch (methodId) {
        default:
          throw new AssertionError();
      }
    }
  }

  public static final io.grpc.ServerServiceDefinition bindService(AsyncService service) {
    return io.grpc.ServerServiceDefinition.builder(getServiceDescriptor())
        .addMethod(
          getAnalyzeGuitarMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              edu.rutmiit.demo.grpc.AnalyzeGuitarRequest,
              edu.rutmiit.demo.grpc.GuitarAnalysisResponse>(
                service, METHODID_ANALYZE_GUITAR)))
        .build();
  }

  private static abstract class GuitarAnalyticsBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoFileDescriptorSupplier, io.grpc.protobuf.ProtoServiceDescriptorSupplier {
    GuitarAnalyticsBaseDescriptorSupplier() {}

    @java.lang.Override
    public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
      return edu.rutmiit.demo.grpc.GuitarAnalyticsOuterClass.getDescriptor();
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
      return getFileDescriptor().findServiceByName("GuitarAnalytics");
    }
  }

  private static final class GuitarAnalyticsFileDescriptorSupplier
      extends GuitarAnalyticsBaseDescriptorSupplier {
    GuitarAnalyticsFileDescriptorSupplier() {}
  }

  private static final class GuitarAnalyticsMethodDescriptorSupplier
      extends GuitarAnalyticsBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
    private final java.lang.String methodName;

    GuitarAnalyticsMethodDescriptorSupplier(java.lang.String methodName) {
      this.methodName = methodName;
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.MethodDescriptor getMethodDescriptor() {
      return getServiceDescriptor().findMethodByName(methodName);
    }
  }

  private static volatile io.grpc.ServiceDescriptor serviceDescriptor;

  public static io.grpc.ServiceDescriptor getServiceDescriptor() {
    io.grpc.ServiceDescriptor result = serviceDescriptor;
    if (result == null) {
      synchronized (GuitarAnalyticsGrpc.class) {
        result = serviceDescriptor;
        if (result == null) {
          serviceDescriptor = result = io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
              .setSchemaDescriptor(new GuitarAnalyticsFileDescriptorSupplier())
              .addMethod(getAnalyzeGuitarMethod())
              .build();
        }
      }
    }
    return result;
  }
}
