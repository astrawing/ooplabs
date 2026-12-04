import java.util.Map;

@FunctionalInterface
public interface CustomerDecision {
    boolean acceptPartial(Map<Product, Integer> missing, long expectedAt);
}
