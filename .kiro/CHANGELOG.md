# Changelog

## Version 6.0.0 - Cross-Platform Support (2026-03-18)

### Major Changes

**Cross-Platform Compatibility**
- Added support for Claude Code with full feature parity
- Added basic support for Cursor, Windsurf, and other AI assistants
- Automatic environment detection and tool adaptation
- Platform-specific optimizations for each environment

### New Features

**Environment Detection System**
- Auto-detects Kiro IDE, Claude Code, and generic platforms
- Stores platform information in workflow-state.json
- Adapts tool usage automatically based on detected platform

**Claude Code Integration**
- CLAUDE.md template for context persistence
- Updated Business Analyst phase to generate CLAUDE.md
- Leverages Claude Code's memory system
- Full support for Agent tool and task tracking

**Adaptive Tool Mapping**
- Kiro: fsWrite, fsAppend, readMultipleFiles, invokeSubAgent
- Claude Code: Write, Edit, Read (parallel), Agent
- Other: Write, Edit, Read (sequential)

**Platform-Specific Directory Structures**
- Kiro: .kiro/specs, .kiro/steering, .kiro/skills
- Claude Code: .claude/specs, .claude/steering, .claude/skills
- Other: .ai/specs, .ai/steering, .ai/skills
- Common: .aidlc/workflow (all platforms)

### Updated Files

**Core Files**
- `SKILL.md`: Environment detection, path configuration, parallel mode updates
- `README.md`: Cross-platform installation instructions, compatibility matrix

**Phase Prompts** (Tool compatibility updates)
- `business-analyst.md`: CLAUDE.md generation, environment-aware file ops
- `product-owner.md`: Tool compatibility rules
- `solution-architect.md`: Tool compatibility rules
- `software-architect.md`: Tool compatibility rules
- `tech-lead.md`: Tool compatibility rules
- `software-engineer.md`: Task tracking compatibility, file operations

**Shared References**
- `workflow-state.md`: Platform field, context recovery strategies
- `workflow-rules.md`: Tool compatibility section

**New Files**
- `assets/claude-md-template.md`: Context persistence for Claude Code
- `references/guides/cross-platform-compatibility.md`: Comprehensive platform guide

### Compatibility

**Fully Supported (All Features)**
- Kiro IDE
- Kiro CLI
- Claude Code

**Basic Support (Core Features)**
- Cursor
- Windsurf
- Other AI assistants with file system access

### Migration from v5.0.0

**For Existing Kiro Users**
- No changes required — v6.0.0 is fully backward compatible
- Existing workflows will continue to work without modification
- Optional: Add platform field to existing workflow-state.json files

**For New Claude Code Users**
1. Install skill to `.claude/skills/aidlc/`
2. CLAUDE.md will be generated automatically during Phase 1
3. Use standard Claude Code tools (Write, Edit, Read, Agent)

**For Other Platform Users**
1. Install skill to `.ai/skills/aidlc/`
2. Expect manual context management
3. Use standard implementation mode

### Breaking Changes

None — v6.0.0 is fully backward compatible with v5.0.0

### Known Limitations

**Claude Code**
- Parallel mode may execute tasks sequentially internally (platform limitation)
- Manual CLAUDE.md updates recommended after context compaction

**Other Platforms**
- No automatic context injection
- Standard implementation mode only
- Manual workflow state management

### Contributors

- AI-DLC Maintainers
- Cross-platform compatibility analysis and implementation

---

## Version 5.0.0 - Skill-Based Architecture (Previous Release)

Major refactoring to skill-based architecture for Kiro IDE.

**Key Features:**
- Skill-based entry point (SKILL.md)
- Direct phase execution (no sub-agent delegation)
- Persona-driven phases
- Decision gates with validation
- Incremental mode
- Parallel implementation
- Context-efficient loading

---

For detailed upgrade instructions, see MIGRATION.md
