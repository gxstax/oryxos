package io.oryxos.core.profile;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/** Immutable exact-name index of Agent profiles. */
public final class ProfileRegistry {

  private final Map<String, Profile> profiles;

  public ProfileRegistry(Collection<Profile> profiles) {
    Objects.requireNonNull(profiles, "profiles must not be null");
    Map<String, Profile> index = new LinkedHashMap<>();
    for (Profile profile : profiles) {
      Objects.requireNonNull(profile, "profile must not be null");
      Profile previous = index.putIfAbsent(profile.name(), profile);
      if (previous != null) {
        throw new IllegalArgumentException("Duplicate profile name: " + profile.name());
      }
    }
    this.profiles = Map.copyOf(index);
  }

  public Profile get(String name) {
    Objects.requireNonNull(name, "name must not be null");
    Profile profile = profiles.get(name);
    if (profile == null) {
      throw new IllegalArgumentException("Profile not found: " + name);
    }
    return profile;
  }

  public boolean contains(String name) {
    return profiles.containsKey(name);
  }

  public Collection<Profile> profiles() {
    return profiles.values();
  }
}
