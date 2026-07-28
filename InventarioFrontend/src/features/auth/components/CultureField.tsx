import { useEffect, useRef } from "react";
import styles from "./CultureField.module.css";

interface Colony {
  x: number;
  y: number;
  r: number;
  vx: number;
  vy: number;
  hue: "accent" | "gold";
}

/**
 * Fondo animado del login: colonias flotando y conectándose, como una
 * placa de cultivo vista al microscopio. Puramente decorativo — se apaga
 * solo si el usuario prefiere menos movimiento.
 */
export function CultureField() {
  const canvasRef = useRef<HTMLCanvasElement>(null);

  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;

    const prefersReducedMotion = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
    const ctx = canvas.getContext("2d");
    if (!ctx) return;

    const styleRef = getComputedStyle(document.documentElement);
    const accent = styleRef.getPropertyValue("--accent").trim() || "#52d6c5";
    const gold = styleRef.getPropertyValue("--gold").trim() || "#e0b563";

    let width = 0;
    let height = 0;
    let dpr = Math.min(window.devicePixelRatio || 1, 2);

    function resize() {
      const rect = canvas!.getBoundingClientRect();
      width = rect.width;
      height = rect.height;
      canvas!.width = width * dpr;
      canvas!.height = height * dpr;
      ctx!.setTransform(dpr, 0, 0, dpr, 0, 0);
    }

    resize();
    window.addEventListener("resize", resize);

    const COUNT = 26;
    const colonies: Colony[] = Array.from({ length: COUNT }, () => ({
      x: Math.random() * width,
      y: Math.random() * height,
      r: 1.6 + Math.random() * 3.4,
      vx: (Math.random() - 0.5) * 0.14,
      vy: (Math.random() - 0.5) * 0.14,
      hue: Math.random() > 0.82 ? "gold" : "accent",
    }));

    let frame = 0;
    let raf = 0;

    function draw() {
      ctx!.clearRect(0, 0, width, height);

      for (const c of colonies) {
        c.x += c.vx;
        c.y += c.vy;
        if (c.x < -10) c.x = width + 10;
        if (c.x > width + 10) c.x = -10;
        if (c.y < -10) c.y = height + 10;
        if (c.y > height + 10) c.y = -10;
      }

      for (let i = 0; i < colonies.length; i++) {
        for (let j = i + 1; j < colonies.length; j++) {
          const a = colonies[i];
          const b = colonies[j];
          const dx = a.x - b.x;
          const dy = a.y - b.y;
          const dist = Math.sqrt(dx * dx + dy * dy);
          if (dist < 130) {
            ctx!.strokeStyle = accent;
            ctx!.globalAlpha = (1 - dist / 130) * 0.16;
            ctx!.lineWidth = 1;
            ctx!.beginPath();
            ctx!.moveTo(a.x, a.y);
            ctx!.lineTo(b.x, b.y);
            ctx!.stroke();
          }
        }
      }

      for (const c of colonies) {
        ctx!.globalAlpha = 1;
        const color = c.hue === "gold" ? gold : accent;
        const pulse = 1 + Math.sin(frame / 46 + c.x) * 0.18;
        ctx!.beginPath();
        ctx!.fillStyle = color;
        ctx!.globalAlpha = 0.85;
        ctx!.arc(c.x, c.y, c.r * pulse, 0, Math.PI * 2);
        ctx!.fill();
        ctx!.globalAlpha = 0.16;
        ctx!.beginPath();
        ctx!.arc(c.x, c.y, c.r * pulse * 3.2, 0, Math.PI * 2);
        ctx!.fill();
      }

      frame++;
      if (!prefersReducedMotion) {
        raf = requestAnimationFrame(draw);
      }
    }

    draw();

    return () => {
      window.removeEventListener("resize", resize);
      cancelAnimationFrame(raf);
    };
  }, []);

  return <canvas ref={canvasRef} className={styles.canvas} aria-hidden="true" />;
}
