package arcane_andre.fantasia_core.item;

import java.util.Objects;
import java.util.function.Supplier;

public class MemoizedSupplier<T> implements Supplier<T> {
    private T value;
    private final Supplier<T> supplier;

    public MemoizedSupplier(Supplier<T> supplier) {
        this.supplier = supplier;
    }

    public T get() {
        if (this.value == null) {
            synchronized(this.supplier) {
                if (this.value == null) {
                    this.value = Objects.requireNonNull(this.supplier.get());
                }
            }
        }
        return this.value;
    }
}