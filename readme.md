# Promise of JavaScript In Java

A pure Java implementation of JavaScript's Promise pattern, built entirely with standard Java features—no additional threading or `Future` dependencies required.

## ✨ Current Features
- ✅ Full Promise/A+ compliant `then()` method chaining
- ✅ Comprehensive error handling with `catch()`
- ✅ 100% Java standard library implementation
- ✅ Synchronous and asynchronous operation support

## 🚧 Roadmap
- Advanced Promise combinators (`all()`, `race()`, `any()`)
- Enhanced cancellation support
- Performance optimizations

## 📚 How to use it?

Just import the class `PromiseJava`, then construct it like this:

```java
import org.example.mine.PromiseJava;

void main() {
    PromiseJava<String> promiseJava = new PromiseJava((resolve, reject) -> {
        resolve.accept("Hello world!");
    });
    promiseJava.then(value->{
        System.out.println("The value here is " + value);
        return null;
    });
}
```

Run the code, and you'll get the String.

## ❓ More Examples?

For more usages, check the `test` directory.