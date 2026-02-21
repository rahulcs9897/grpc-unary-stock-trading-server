package com.java.stock_trading_server.service;

import com.java.stock_trading_server.entity.Stock;
import com.java.stock_trading_server.repository.StockRepository;
import com.stocktradingserver.StockRequest;
import com.stocktradingserver.StockResponse;
import com.stocktradingserver.StockTradingServiceGrpc;
import io.grpc.stub.StreamObserver;
import org.springframework.grpc.server.service.GrpcService;

/*
Annotation:@GrpcService
    Automatically binds it to the gRPC server
    Exposes RPC methods defined in .proto
StockTradingServiceImplBase: Created in target class and we should extend it.
getStockPrice():
    has void type but we will use StreamObserver onNext() which keeps on sending events to client.
 StreamObserver is how the server sends responses back to the client.
 */
@GrpcService
public class StockTradingServerServiceImpl extends StockTradingServiceGrpc.StockTradingServiceImplBase {

    private final StockRepository stockRepository;

    public StockTradingServerServiceImpl(StockRepository stockRepository) {
        this.stockRepository = stockRepository;
    }

    @Override
    public void getStockPrice(StockRequest request,
                              StreamObserver<StockResponse> responseObserver) {
        String stockSymbol = request.getStockSymbol();
        Stock stockEntity = stockRepository.findByStockSymbol(stockSymbol);
        StockResponse stockResponse = StockResponse.newBuilder()
                .setStockSymbol(stockEntity.getStockSymbol())
                .setPrice(stockEntity.getPrice())
                .setTimestamp(stockEntity.getLastUpdated().toString())
                .build();

        responseObserver.onNext(stockResponse);// send response
        responseObserver.onCompleted();  // close connection
    }
}

/*

Backpressure: The receiver tells the sender to slow down if it cannot handle data fast enough.
    Usage: responseObserver.isReady()

Async Streaming: Server can send data without blocking a thread instead of Thread.sleep()
    Sending multiple responses over time instead of returning one response immediately.

Non-Blocking IO: Thread does not wait. It continues handling other requests.


 */