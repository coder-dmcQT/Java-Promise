package org.example.mine;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;

public class PromiseJava<T> {

    public enum PromiseJavaStatus  {
        pending,
        success,
        failure
    }


    private PromiseJavaStatus status = PromiseJavaStatus.pending;

    private T result = null;

    private Object error = null;

    public Consumer<T> thenFunc = null;

    public Consumer<Object> errorFunc = null;

    /**
     * Traps property set event, fire related then or catch handler
     * @param status
     */
    private void setStatus(PromiseJavaStatus status) {
        this.status = status;
        // If then or catch function is configured, trigger the caller with value passing in
        if (this.status != PromiseJavaStatus.failure) {
            if (this.thenFunc != null) {
                this.thenFunc.accept(this.result);
            }
        } else {
            if (this.errorFunc != null) {
                this.errorFunc.accept(this.error);
            }
        }
    }

    public PromiseJava(BiConsumer<Consumer<T>, Consumer<Object>> executor) {
        Consumer<T> resolve = value -> {
            synchronized (this) {
                // if the promise already settled, no further handles
                if (status != PromiseJavaStatus.pending) {
                    return;
                }
                // if passing a promise, waiting for its accomplishment
                if (value instanceof PromiseJava) {
                    // pass handlers
                    ((PromiseJava<?>) value).thenFunc = result -> {
                        this.result = (T) result;
                        this.setStatus(PromiseJavaStatus.success);
                    };
                    ((PromiseJava<?>) value).errorFunc = error -> {
                        this.error = error;
                        this.setStatus(PromiseJavaStatus.failure);
                    };
                    return;
                }
                // if not, just redefine properties
                this.result = value;
                this.setStatus(PromiseJavaStatus.success);
            }
        };

        // like the above, but error handler
        Consumer<Object> rejectFunc = value -> {
            synchronized (this) {
                if (status != PromiseJavaStatus.pending) {
                    return;
                }
                if (value instanceof PromiseJava) {
                    ((PromiseJava<?>) value).errorFunc = error -> {
                        this.error = error;
                        this.setStatus(PromiseJavaStatus.failure);
                    };
                    ((PromiseJava<?>) value).thenFunc = result -> {
                        this.result = (T) result;
                        this.setStatus(PromiseJavaStatus.success);
                    };
                    return;
                }
                if (value != null) {
                    this.error = value;
                    this.setStatus(PromiseJavaStatus.failure);

                } else {
                    this.result = null;
                    this.setStatus(PromiseJavaStatus.success);
                }
            }
        };
        // directly execute, capture failure for in-chain promises
        try {
            executor.accept(resolve, rejectFunc);
        } catch (Exception e) {
            this.error = e;
            this.setStatus(PromiseJavaStatus.failure);
        }
    }

    // overload simple then handler, just need its resolved value
    public PromiseJava<Object> then(Function<T, Object> onResolve) {
        // by definition, you should directly return a new promise as below
        return new PromiseJava<>((resolve, reject)->{
            // if current promise is settled, pass the result to onResolve, the value returned from that, will be resolved to the newly-created promise
            if (this.status != PromiseJavaStatus.pending) {
                if (this.status == PromiseJavaStatus.success) {
                    resolve.accept(onResolve.apply(this.result));
                } else {
                    throw new Error("Promise onResolve failed");
                }
            } else {
                // if not, passing then or catch handler, waiting for settlement of current promise
                this.thenFunc = previousResult -> {
                    try {
                        resolve.accept(onResolve.apply(previousResult));
                    } catch (Exception e) {
                        reject.accept(e.getMessage());
                    }
                };
                this.errorFunc = reason -> {
                    throw new Error(reason != null ? reason.toString() : "Promise Rejected!");
                };
            }
        });
    }

    // catch handler, direct return of new promise is also done
    public PromiseJava<Object> catchError(Function<Object, Object> onReject) {
        return new PromiseJava<>((resolve, reject) ->{
            if (this.status != PromiseJavaStatus.pending) {
                if (this.status == PromiseJavaStatus.success) {
                    resolve.accept(this.result);
                } else {
                    reject.accept(onReject.apply(this.error));
                }
            } else {
                this.thenFunc = resolve::accept;
                this.errorFunc = reason -> {
                    reject.accept(onReject.apply(reason));
                };
            }
        });
    }

    // overload method, passing onResolve and onReject handler at once call
    public PromiseJava<Object> then(Function<T, Object> onResolve, Function<Object, Object> onReject) {
        return new PromiseJava<>((resolve, reject)->{
            if (this.status != PromiseJavaStatus.pending) {
                if (this.status == PromiseJavaStatus.success) {
                    resolve.accept(onResolve.apply(this.result));
                } else {
                    reject.accept(onReject.apply(this.error));
                }
            } else {
                this.thenFunc = previousResult -> {
                    resolve.accept(onResolve.apply(previousResult));
                };
                this.errorFunc = reason -> {
                    reject.accept(onReject.apply(reason));
                };
            }
        });
    }

}


