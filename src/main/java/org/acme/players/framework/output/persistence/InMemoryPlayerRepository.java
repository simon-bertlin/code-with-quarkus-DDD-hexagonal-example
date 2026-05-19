package org.acme.players.framework.output.persistence;

import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.acme.players.domain.Player;
import org.acme.players.domain.repository.PlayerRepository;
import org.acme.players.domain.valueobjects.PlayerId;

@ApplicationScoped
public class InMemoryPlayerRepository implements PlayerRepository {

    private final Map<String, Player> store = new ConcurrentHashMap<>();

    @Override
    public Optional<Player> findById(PlayerId id) {
        Objects.requireNonNull(id);
        return Optional.ofNullable(store.get(id.value()));
    }

    @Override
    public List<Player> findAll() {
        return store.values().stream()
                .sorted((a, b) -> a.id().value().compareTo(b.id().value()))
                .toList();
    }

    @Override
    public void save(Player player) {
        Objects.requireNonNull(player);
        store.put(player.id().value(), player);
    }
}
