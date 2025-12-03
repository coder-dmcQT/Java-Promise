import org.example.mine.PromiseJava;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class BasicTest {

    @Test
    public void testBasicResolve() {
        final String basicStringReturn = "works!";
        var promise = new PromiseJava<String>((resolve, reject) -> {
            resolve.accept(basicStringReturn);
        });
        promise.then(value -> {
            System.out.println("the result here " + value);
            assertEquals(basicStringReturn, value);
            return null;
        });
    }

    @Test
    public void testInChainReturn() {
        var promise = new PromiseJava<Integer>((resolve, reject) -> {
            resolve.accept(1);
        });
        promise.then(value -> value + 10)
                .then(value -> {
                    assertEquals(11, value);
                    return null;
                });
    }

    @Test
    public void testTimeoutResolve() {
        var promise = new PromiseJava<Integer>((resolve, reject) -> {
            new Thread(() -> {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                resolve.accept(1);
            }).start();
        });
        promise.then(value -> new PromiseJava<Integer>((resolve, reject) -> {
                    new Thread(() -> {
                        try {
                            Thread.sleep(1000);
                        } catch (InterruptedException e) {
                            throw new RuntimeException(e);
                        }
                        resolve.accept(value + 10);
                    }).start();
                }))
                .then(value -> {
                    assertEquals(11, value);
                    return null;
                });
    }
}
