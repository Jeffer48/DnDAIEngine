# Data Schemas Reference

Este documento describe los esquemas JSON de todos los datos flexibles almacenados en la base de datos.

## Character Data

Almacenado en: `characters.data` y `game_character.data`

```json
{
  "name": "Falomir",
  "class": "Bardo",
  "level": 1,
  "experience": 0,
  "background": "Criminal",
  "race": "Humano",
  "stats": {
    "hp": {
      "max": 10,
      "current": 10,
      "temp": 0
    },
    "ac": 14,
    "proficiency_bonus": 2,
    "attributes": {
      "strength": 10,
      "dexterity": 16,
      "constitution": 12,
      "intelligence": 16,
      "wisdom": 8,
      "charisma": 16
    },
    "spell_slots": {
      "1": {
        "max": 2,
        "current": 2
      }
    }
  },
  "skills_proficient": ["persuasion", "deception", "stealth", "perception"],
  "weapons": [
    {
      "name": "Daga",
      "damage": "1d4",
      "type": "melee",
      "properties": ["finesse", "light"]
    }
  ],
  "armor": {
    "name": "Armadura de Cuero",
    "ac": 11,
    "type": "light"
  },
  "inventory": [
    {
      "name": "Herramientas de Ladron",
      "type": "tool"
    },
    {
      "name": "Pocion de Curacion",
      "type": "potion",
      "effect": "heal_2d4+2",
      "quantity": 2
    }
  ],
  "spells_known": [
    {
      "name": "Burla Danina",
      "level": 0,
      "damage": "1d4",
      "type": "spell_attack",
      "range": "near",
      "save": "WIS"
    },
    {
      "name": "Palabra de Curacion",
      "level": 1,
      "damage": "1d4+3",
      "type": "heal",
      "range": "near"
    }
  ],
  "wallet": {
    "gold": 15,
    "silver": 0,
    "copper": 0
  }
}
```

## World State

Almacenado en: `game_world_state` (campos separados + JSON para companions, flags, economy)

### Estructura completa (reconstruida):

```json
{
  "current_location": "main_city",
  "time_day": 1,
  "time_hour": 20,
  "time_period": "evening",
  "weather": "clear",
  "companions": ["npc_001", "npc_002"],
  "flags": {
    "opening_done": true,
    "start_context": {
      "title": "La Taberna del Sol Poniente",
      "initial_context": "El jugador llega a Oakhurst...",
      "inciting_incident": "Los Hucrele han desaparecido...",
      "narrative_goal": "Investigar la desaparición...",
      "starting_npc": "npc_001",
      "opening_line": "Bienvenido, forastero..."
    },
    "actor_mode": {
      "active": false,
      "npc_id": "",
      "turn_count": 0
    },
    "combat": {
      "active": false,
      "state": {}
    },
    "world_events": [
      {
        "type": "npc_death",
        "description": "El bandido fue derrotado",
        "location": "forest_path",
        "significance": "local",
        "timestamp": "2026-05-05T20:30:00Z"
      }
    ]
  },
  "economy": {}
}
```

## NPC Data

Almacenado en: `campaign_npcs.data`, `game_npcs.data`, `game_temporal_npcs.data`

```json
{
  "id": "npc_001",
  "name": "Gara Hilltopple",
  "race": "Halfling",
  "age": 45,
  "gender": "female",
  "job": "Tabernera",
  "appearance": "Mujer halfling de mediana edad, cabello castaño recogido, delantal manchado",
  "personality": "Amable pero preocupada, habla en voz baja",
  "motivation": {
    "primary": "Mantener su taberna a flote",
    "secondary": "Proteger a su familia"
  },
  "secrets": [
    "Sabe más de lo que dice sobre los Hucrele"
  ],
  "knowledge": [
    "Los Hucrele desaparecieron hace 2 semanas",
    "Hay rumores de una ciudadela al norte"
  ],
  "shop_inventory": [
    {
      "item_id": "potion_healing",
      "quantity": 3,
      "price_gp": 50
    }
  ],
  "wallet": {
    "gold": 25,
    "silver": 10,
    "copper": 0
  },
  "location_id": "tavern",

  "disposition": {
    "player": {
      "trust": 0,
      "fear": 0,
      "respect": 0,
      "history": []
    }
  },
  "emotions": {
    "current": "preocupada",
    "intensity": "media"
  },
  "revealed_secrets": [],
  "motivation_override": null,
  "is_alive": true,
  "is_companion": false,
  "conversation_memory": [],
  "companion_memory": []
}
```

### Campos dinámicos (se actualizan durante el juego):

- `disposition`: Relación con el jugador y otros NPCs
- `knowledge`: Lo que el NPC sabe
- `emotions`: Estado emocional actual
- `revealed_secrets`: Secretos que ha revelado al jugador
- `motivation_override`: Motivación temporal (ej: "ayudar al jugador")
- `is_alive`: Si el NPC está vivo
- `is_companion`: Si es compañero del jugador
- `conversation_memory`: Memorias de conversaciones pasadas
- `companion_memory`: Memorias específicas como compañero

## Location Data

Almacenado en: `campaign_locations.data`, `game_locations.data`

```json
{
  "id": "main_city",
  "name": "Oakhurst",
  "type": "town",
  "description": "Un pequeño pueblo rodeado de colinas y bosques...",
  "population": 234,
  "notable_features": [
    "Taberna del Sol Poniente",
    "Templo de Pelor",
    "Mercado central"
  ],
  "connections": {
    "north": "forest_path",
    "south": "road_to_city",
    "east": "hills",
    "west": "river"
  },
  "npcs_present": ["npc_001", "npc_002", "npc_003"],
  "time_dependent": {
    "night": {
      "description": "Las calles están vacías, solo se oyen los grillos",
      "npcs_present": []
    }
  }
}
```

### Dungeon Room (tipo especial de location):

```json
{
  "type": "dungeon_room",
  "dungeon_id": "dungeon_cueva_misteriosa",
  "dungeon_name": "Cueva Misteriosa",
  "room_number": 1,
  "name": "Sala de Entrada",
  "description": "Una sala húmeda con estalactitas...",
  "exits": {
    "north": "dungeon_cueva_misteriosa_room_02",
    "south": false,
    "east": "dungeon_cueva_misteriosa_room_03",
    "west": false
  },
  "explored": true,
  "features": [
    "Huesos esparcidos por el suelo",
    "Antorchas apagadas en las paredes"
  ],
  "encounter": {
    "type": "goblin",
    "count": 2,
    "description": "Dos goblins armados con lanzas"
  },
  "treasure": {
    "coins": {
      "gold": "2d6",
      "silver": "3d10"
    },
    "items": [
      {
        "item_id": "potion_healing",
        "chance": 30
      }
    ]
  },
  "defeated": false,
  "looted": false
}
```

## Quest Data

Almacenado en: `campaign_quests.data`, `game_quests.data`

```json
{
  "id": "quest_main_001",
  "title": "La Ciudadela Sin Sol",
  "type": "main_quest",
  "description": "Investigar la desaparición de la familia Hucrele...",
  "status": "active",
  "milestones": [
    {
      "id": "ms_001",
      "description": "Hablar con Gara Hilltopple",
      "location": "tavern",
      "completed": false
    },
    {
      "id": "ms_002",
      "description": "Encontrar la entrada a la Ciudadela",
      "location": "forest_path",
      "completed": false
    },
    {
      "id": "ms_003",
      "description": "Rescatar a los Hucrele",
      "location": "sunless_citadel",
      "completed": false
    }
  ],
  "discovered_milestones": ["ms_001"],
  "player_notes": "Gara mencionó algo sobre un camino al norte...",
  "rewards": {
    "xp": 500,
    "gold": 100,
    "items": []
  }
}
```

## Delta Data

Almacenado en: `game_deltas.changes` y `game_deltas.agents_used`

```json
{
  "turn": 15,
  "timestamp": "2026-05-05T20:30:00Z",
  "player_input": "Entro a la taberna",
  "changes": {
    "location": {
      "from": "plaza",
      "to": "taberna"
    },
    "time": {
      "advance": "10min"
    },
    "weather": "rain",
    "flags": {
      "visited_tavern": true
    },
    "npc_move": {
      "npc_001": "taberna"
    }
  },
  "agents_used": ["director", "cronista", "bard"]
}
```

## History Message

Almacenado en: `game_history` (tabla, no JSON)

```json
{
  "agent": "director",
  "role": "assistant",
  "content": "El jugador entra a la taberna...",
  "tool_calls": [
    {
      "id": "call_abc123",
      "type": "function",
      "function": {
        "name": "narrate",
        "arguments": "{\"snapshot\": \"...\", \"intent\": \"scene_description\", \"tone\": \"neutral\"}"
      }
    }
  ]
}
```

## Monster Data (Game Data)

Almacenado en: `game_monsters.data`

```json
{
  "id": "goblin",
  "name": "Goblin",
  "type": "humanoid",
  "size": "small",
  "ac": 15,
  "hp_max": 7,
  "hp_current": 7,
  "speed": "30 ft",
  "str_mod": 1,
  "dex_mod": 2,
  "con_mod": 0,
  "int_mod": 0,
  "wis_mod": -1,
  "cha_mod": -1,
  "attack_bonus": 4,
  "weapon_name": "Scimitar",
  "weapon_damage": "1d6+2",
  "xp": 50,
  "loot": {
    "coins": {
      "gold": "0",
      "silver": "2d6",
      "copper": "1d10"
    },
    "items": [
      {
        "item_id": "dagger",
        "chance": 50
      }
    ]
  },
  "abilities": [
    "Nimble Escape: Puede usar Disengage o Hide como bonus action"
  ]
}
```

## Weapon Data (Game Data)

Almacenado en: `game_weapons.data`

```json
{
  "id": "longsword",
  "name": "Espada Larga",
  "type": "melee",
  "damage": "1d8",
  "damage_type": "slashing",
  "properties": ["versatile"],
  "versatile_damage": "1d10",
  "weight": 3,
  "cost_gp": 15
}
```

## Armor Data (Game Data)

Almacenado en: `game_armor.data`

```json
{
  "id": "chain_mail",
  "name": "Cota de Malla",
  "type": "heavy",
  "ac": 16,
  "stealth_disadvantage": true,
  "str_requirement": 13,
  "weight": 55,
  "cost_gp": 75
}
```

## Spell Data (Game Data)

Almacenado en: `game_spells.data`

```json
{
  "id": "fire_bolt",
  "name": "Rayo de Fuego",
  "level": 0,
  "school": "evocation",
  "casting_time": "1 action",
  "range": "120 feet",
  "components": ["V", "S"],
  "duration": "instantaneous",
  "damage": "1d10",
  "damage_type": "fire",
  "type": "spell_attack",
  "description": "Lanzas un rayo de fuego a una criatura..."
}
```

## Item Data (Game Data)

Almacenado en: `game_items.data`

```json
{
  "id": "potion_healing",
  "name": "Poción de Curación",
  "type": "potion",
  "rarity": "common",
  "effect": "heal_2d4+2",
  "description": "Recuperas 2d4+2 puntos de golpe",
  "weight": 0.5,
  "cost_gp": 50
}
```

## Class Data (Game Data)

Almacenado en: `game_classes.data`

```json
{
  "id": "bard",
  "name": "Bardo",
  "hit_dice": "1d8",
  "primary_ability": "charisma",
  "saving_throws": ["dexterity", "charisma"],
  "skill_choices": 3,
  "skill_options": [
    "acrobatics", "animal_handling", "arcana", "athletics",
    "deception", "history", "insight", "intimidation",
    "investigation", "medicine", "nature", "perception",
    "performance", "persuasion", "religion", "sleight_of_hand",
    "stealth", "survival"
  ],
  "proficiencies": {
    "armor": ["light"],
    "weapons": ["simple", "hand_crossbow", "longsword", "rapier", "shortsword"],
    "tools": ["musical_instrument_3"]
  },
  "spellcasting": {
    "ability": "charisma",
    "type": "known",
    "slots_per_level": {
      "1": [2],
      "2": [3],
      "3": [4, 2],
      "4": [4, 3],
      "5": [4, 3, 2]
    }
  },
  "progression": {
    "1": {
      "proficiency_bonus": 2,
      "features": ["spellcasting", "bardic_inspiration_d6"],
      "spells_known": 4,
      "spell_slots": {"1": 2},
      "cantrips_known": 2
    },
    "2": {
      "proficiency_bonus": 2,
      "features": ["jack_of_all_trades", "song_of_rest_d6"],
      "spells_known": 5,
      "spell_slots": {"1": 3}
    },
    "3": {
      "proficiency_bonus": 2,
      "features": ["bard_college", "expertise"],
      "spells_known": 6,
      "spell_slots": {"1": 4, "2": 2}
    }
  }
}
```

## Combat State (Runtime)

No se almacena en BD, es estado en memoria durante combate:

```json
{
  "active": true,
  "round": 3,
  "initiative_order": ["player", "npc_001", "mon_goblin_1", "mon_goblin_2"],
  "combatants": {
    "player": {
      "id": "player",
      "name": "Falomir",
      "team": "player",
      "ac": 14,
      "hp_current": 8,
      "hp_max": 10,
      "str_mod": 0,
      "dex_mod": 3,
      "wis_mod": -1,
      "attack_bonus": 5,
      "weapon_name": "Daga",
      "weapon_damage": "1d4+3",
      "spell_attack_bonus": 5,
      "spell_save_dc": 13,
      "spell_slots": {"1": {"max": 2, "current": 1}},
      "spells_known": [...],
      "status": [],
      "distance_to_player": "close",
      "is_companion": false
    },
    "mon_goblin_1": {
      "id": "mon_goblin_1",
      "name": "Goblin 1",
      "team": "enemy",
      "ac": 15,
      "hp_current": 0,
      "hp_max": 7,
      "str_mod": 1,
      "dex_mod": 2,
      "wis_mod": -1,
      "attack_bonus": 4,
      "weapon_name": "Scimitar",
      "weapon_damage": "1d6+2",
      "status": ["dead"],
      "distance_to_player": "close",
      "is_companion": false
    }
  },
  "player_fled": false
}
```

## Event Catalog

Almacenado en: `assets/events_catalog.json`

```json
{
  "combat": [
    {
      "id": "bandit_ambush",
      "name": "Emboscada de bandidos",
      "weight": 3,
      "locations": ["road", "forest", "mountain"],
      "time": ["night", "dusk"],
      "distance_min": 1,
      "hostile_types": ["bandit", "bandit"],
      "context": "Bandidos saltan desde los arbustos exigiendo oro"
    }
  ],
  "terrain": [
    {
      "id": "river_crossing",
      "name": "Rio caudaloso",
      "weight": 4,
      "locations": ["road", "forest", "plains"],
      "distance_min": 1,
      "skill_check": {
        "ability": "athletics",
        "dc": [10, 15]
      },
      "failure_consequence": "dano o perdida de equipo"
    }
  ],
  "npc_encounter": [...],
  "city": [...],
  "ambient": [...],
  "discovery": [...]
}
```
