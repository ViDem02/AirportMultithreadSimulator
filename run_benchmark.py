#!/opt/homebrew/bin/python3
"""Run repeatable CLI benchmarks for the Airport Multithread Simulator."""

from __future__ import annotations

import argparse
import csv
import json
import os
import subprocess
import sys
import time
import re
import tempfile
from datetime import date
from pathlib import Path


ROOT = Path(__file__).resolve().parent
CONFIG = ROOT / "ConfigFiles" / "config.json"
DEFAULT_OUTPUT = ROOT / "benchmark_airport.csv"


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--workloads", nargs="+", type=int, default=[3, 10, 25, 50])
    parser.add_argument("--repetitions", type=int, default=10)
    parser.add_argument("--clock-ms", type=int, default=10)
    parser.add_argument("--timeout", type=int, default=180)
    parser.add_argument("--output", type=Path, default=DEFAULT_OUTPUT)
    parser.add_argument(
        "--java-classpath",
        default="out/production/AirportMultithreadSimulator:lib/*",
        help="Classpath containing compiled project classes and dependencies.",
    )
    parser.add_argument("--main-class", default="com.MainCli")
    return parser.parse_args()


def create_workload(config: dict, aircraft_count: int) -> dict:
    flights = config["flightScheduleOptions"]
    generated = []
    for index in range(aircraft_count):
        flight = json.loads(json.dumps(flights[index % len(flights)]))
        flight["airplaneName"] = f"BENCH_FLIGHT_{index + 1}"
        generated.append(flight)
    result = json.loads(json.dumps(config))
    result["flightScheduleOptions"] = generated
    return result


def read_statistics(path: Path) -> dict[str, float]:
    values: dict[str, float] = {}
    with path.open(newline="", encoding="utf-8") as stream:
        for row in csv.DictReader(stream):
            values[row["metric"]] = float(row["value"])
    return values


def run_one(
    classpath: str,
    main_class: str,
    clock_ms: int,
    timeout: int,
    workload: int,
    repetition: int,
    config_path: Path,
    output_dir: Path,
) -> dict[str, object]:
    statistics_path = output_dir / "statistics.csv"
    command = [
        "java",
        f"-Dairport.config.path={config_path}",
        "-cp",
        str(classpath),
        main_class,
        f"--clock-ms={clock_ms}",
    ]
    started = time.monotonic()
    try:
        completed = subprocess.run(
            command,
            cwd=output_dir,
            stdout=subprocess.PIPE,
            stderr=subprocess.STDOUT,
            text=True,
            timeout=timeout,
            check=False,
        )
    except subprocess.TimeoutExpired:
        return failed_row(workload, repetition, clock_ms, "timeout")
    runner_seconds = time.monotonic() - started
    if completed.returncode != 0:
        return failed_row(workload, repetition, clock_ms, "crash")
    if not statistics_path.exists():
        return failed_row(workload, repetition, clock_ms, "missing_statistics")

    values = read_statistics(statistics_path)
    configured = int(values["aircraft_configured"])
    completed_aircraft = int(values["aircraft_completed"])
    status = "success" if completed_aircraft == configured else "incomplete"
    return {
        "run_id": f"{workload}-{repetition}",
        "git_commit": git_commit(),
        "benchmark_date": date.today().isoformat(),
        "java_version": java_version(),
        "os": sys.platform,
        "cpu": os.uname().machine,
        "aircraft_count": workload,
        "resource_configuration": f"2 gates/2 runways/{clock_ms}ms tick",
        "elapsed_ms": f"{values['execution_time'] * 1000:.3f}",
        "completed_operations": int(values["aircraft_completed"]),
        "throughput_aircraft_s": f"{values['throughput_aircraft_per_second']:.6f}",
        "mean_wait_ms": f"{mean_wait(values):.6f}",
        "p95_wait_ms": f"{p95_wait(values):.6f}",
        "max_wait_ms": f"{max_wait(values):.6f}",
        "peak_memory_mb": "",
        "status": status,
        "runner_elapsed_s": f"{runner_seconds:.2f}",
    }


def failed_row(
    workload: int, repetition: int, clock_ms: int, status: str
) -> dict[str, object]:
    return {
        "run_id": f"{workload}-{repetition}",
        "git_commit": git_commit(),
        "benchmark_date": date.today().isoformat(),
        "java_version": java_version(),
        "os": sys.platform,
        "cpu": os.uname().machine,
        "aircraft_count": workload,
        "resource_configuration": f"2 gates/2 runways/{clock_ms}ms tick",
        "completed_operations": "",
        "elapsed_ms": "",
        "throughput_aircraft_s": "",
        "mean_wait_ms": "",
        "p95_wait_ms": "",
        "max_wait_ms": "",
        "peak_memory_mb": "",
        "status": status,
    }


def mean_wait(values: dict[str, float]) -> float:
    waits = [values["runway_average_wait_wall"], values["gate_average_wait_wall"]]
    return sum(waits) / len(waits)


def p95_wait(values: dict[str, float]) -> float:
    waits = [values["runway_p95_wait_wall"], values["gate_p95_wait_wall"]]
    return sum(waits) / len(waits)


def max_wait(values: dict[str, float]) -> float:
    return max(values["runway_max_wait"], values["gate_max_wait"])


def git_commit() -> str:
    result = subprocess.run(
        ["git", "rev-parse", "--short", "HEAD"],
        cwd=ROOT,
        capture_output=True,
        text=True,
        check=True,
    )
    return result.stdout.strip()


def java_version() -> str:
    result = subprocess.run(
        ["java", "-version"],
        capture_output=True,
        text=True,
        check=False,
    )
    first_line = (result.stderr or result.stdout).splitlines()[0]
    match = re.search(r'"([^"]+)"', first_line)
    return match.group(1) if match else first_line


def absolute_classpath(value: str) -> str:
    entries = []
    for entry in value.split(os.pathsep):
        if entry.startswith("/"):
            entries.append(entry)
        else:
            entries.append(str(ROOT / entry))
    return os.pathsep.join(entries)


def write_results(path: Path, rows: list[dict[str, object]]) -> None:
    fields = [
        "run_id",
        "git_commit",
        "benchmark_date",
        "java_version",
        "os",
        "cpu",
        "aircraft_count",
        "resource_configuration",
        "elapsed_ms",
        "completed_operations",
        "throughput_aircraft_s",
        "mean_wait_ms",
        "p95_wait_ms",
        "max_wait_ms",
        "peak_memory_mb",
        "status",
    ]
    with path.open("w", newline="", encoding="utf-8") as stream:
        writer = csv.DictWriter(stream, fieldnames=fields)
        writer.writeheader()
        writer.writerows({field: row.get(field, "") for field in fields} for row in rows)


def main() -> int:
    args = parse_args()
    if args.repetitions < 1 or any(workload < 1 for workload in args.workloads):
        print("Workloads and repetitions must be positive.", file=sys.stderr)
        return 2
    if args.clock_ms < 1:
        print("--clock-ms must be positive.", file=sys.stderr)
        return 2

    original_config = CONFIG.read_bytes()
    rows: list[dict[str, object]] = []
    total = len(args.workloads) * args.repetitions
    run_number = 0

    try:
        base_config = json.loads(original_config)
        classpath = absolute_classpath(args.java_classpath)
        with tempfile.TemporaryDirectory(prefix="airport-benchmark-") as temp:
            temp_root = Path(temp)
            for workload in args.workloads:
                workload_config = temp_root / f"config-{workload}.json"
                workload_config.write_text(
                    json.dumps(create_workload(base_config, workload), indent=2) + "\n",
                    encoding="utf-8",
                )
                for repetition in range(1, args.repetitions + 1):
                    run_number += 1
                    run_dir = temp_root / f"run-{workload}-{repetition}"
                    run_dir.mkdir()
                    print(
                        f"[{run_number}/{total}] aircraft={workload}, "
                        f"repetition={repetition} ...",
                        flush=True,
                    )
                    row = run_one(
                        classpath,
                        args.main_class,
                        args.clock_ms,
                        args.timeout,
                        workload,
                        repetition,
                        workload_config,
                        run_dir,
                    )
                    rows.append(row)
                    print(
                        f"  status={row['status']}, completed={row['completed_operations']}, "
                        f"elapsed={row['elapsed_ms']} ms, "
                        f"throughput={row['throughput_aircraft_s']} aircraft/s",
                        flush=True,
                    )
        write_results(args.output, rows)
        print(f"\nCompleted {len(rows)} runs. Results: {args.output}")
        return 0
    except (OSError, RuntimeError, subprocess.SubprocessError, json.JSONDecodeError) as error:
        print(f"\nBenchmark stopped: {error}", file=sys.stderr)
        return 1
    finally:
        CONFIG.write_bytes(original_config)


if __name__ == "__main__":
    raise SystemExit(main())
