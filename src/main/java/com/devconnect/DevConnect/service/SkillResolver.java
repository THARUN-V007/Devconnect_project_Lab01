package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Turns skill names from a request into Skill entities, creating any that do not exist yet. */
@Component
public class SkillResolver {

    private final SkillRepository skillRepository;

    public SkillResolver(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    public List<Skill> resolve(List<String> names) {
        if (names == null) {
            return new ArrayList<>();
        }
        Map<String, String> unique = new LinkedHashMap<>();
        names.forEach(n -> unique.putIfAbsent(n.trim().toLowerCase(), n.trim()));

        List<Skill> skills = new ArrayList<>();
        for (String name : unique.values()) {
            skills.add(skillRepository.findFirstByNameIgnoreCase(name)
                    .orElseGet(() -> skillRepository.save(new Skill(name, "General"))));
        }
        return skills;
    }
}
