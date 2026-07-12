# Crazy Putting Simulator

Physics Engine • ODE Solvers • Optimization Bots • JavaFX

A physics-based golf simulator that models ball dynamics on arbitrary terrains using numerical ODE solvers and autonomous optimization agents.

Developed as a team project for BSc Data Science & Artificial Intelligence at Maastricht University (Year 1, 2025–2026).

---

## Overview

The simulator models golf ball motion on user-defined sloping terrains, accounting for:

- Gravity and terrain gradients
- Static and kinetic friction
- Walls, sand pits, water hazards, and obstacles
- Collision detection

The physical system is solved numerically using RK4, selected for its superior accuracy-computation trade-off after benchmarking against multiple solvers.

Three autonomous agents search for optimal shot parameters:

- **Rule-Based Bot** — analytical baseline using terrain geometry
- **Hill-Climbing Bot** — iterative optimization over angle and velocity
- **Newton-Raphson Bot** — second-order optimization using numerical derivatives

---

## Features

- Full physics engine with configurable simulation parameters
- RK4 numerical ODE solver implemented from scratch
- Three autonomous bot strategies benchmarked across multiple terrains
- Interactive GUI with terrain configuration and course management
- Modular architecture separating physics, bots, terrain, and UI layers

---

## Software Architecture

The project follows a modular event-driven architecture:

**GUI / Input Module** → **GameController (Event Dispatcher)** → **Physics Engine** + **Optimization Bots** + **Terrain Manager** → **ODE Solver Library**

- GUI layer handles all user input and configuration
- GameController dispatches events to the relevant modules
- Physics Engine and Bots operate independently but share the ODE Solver Library
- Terrain Manager provides course data to both the Physics Engine and Bots

---

## My Contribution

This was a team project of 7 students. My primary responsibilities centred on the **user interaction layer and system configuration**:

- Designed and implemented the **Input Module** — handles all user input, course configuration, and simulation parameters
- Built the **GameController** — core event dispatcher connecting user actions to the physics engine and bots
- Developed **SimulationConfig** — manages the full configuration pipeline for courses and terrain settings
- Implemented **gameInterface.fxml** and **TerrainInputInterfaceController** — the complete UI layout and terrain input system
- Contributed to **PredefinedCourse** setup and bot evaluation across terrains
- Led **presentation design and delivery** across all project phases

The input and configuration systems are critical infrastructure — without them, neither the physics engine nor the bots can be initialised or run.

---

## Results

- Hill Climbing achieved the strongest overall performance across benchmark courses
- Newton-Raphson converges rapidly on smooth terrains but struggles on highly nonlinear landscapes
- RK4 provided the best balance between numerical accuracy and computational cost

---

## Technologies

Java • JavaFX • Maven

---

## Running

```bash
git clone <repo-url>
mvn clean javafx:run
```
