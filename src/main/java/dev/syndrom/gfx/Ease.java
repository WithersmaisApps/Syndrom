package dev.syndrom.gfx;

import java.util.function.DoubleUnaryOperator;

/** Easing curves: map progress 0..1 to a shaped progress 0..1. */
public enum Ease implements DoubleUnaryOperator {
    LINEAR {
        @Override
        public double applyAsDouble(double t) {
            return t;
        }
    },
    IN_QUAD {
        @Override
        public double applyAsDouble(double t) {
            return t * t;
        }
    },
    OUT_QUAD {
        @Override
        public double applyAsDouble(double t) {
            return 1.0D - (1.0D - t) * (1.0D - t);
        }
    },
    IN_OUT_QUAD {
        @Override
        public double applyAsDouble(double t) {
            return t < 0.5D ? 2.0D * t * t : 1.0D - Math.pow(-2.0D * t + 2.0D, 2.0D) / 2.0D;
        }
    },
    OUT_CUBIC {
        @Override
        public double applyAsDouble(double t) {
            return 1.0D - Math.pow(1.0D - t, 3.0D);
        }
    },
    IN_OUT_CUBIC {
        @Override
        public double applyAsDouble(double t) {
            return t < 0.5D ? 4.0D * t * t * t : 1.0D - Math.pow(-2.0D * t + 2.0D, 3.0D) / 2.0D;
        }
    },
    OUT_BACK {
        @Override
        public double applyAsDouble(double t) {
            double c1 = 1.70158D;
            double c3 = c1 + 1.0D;
            return 1.0D + c3 * Math.pow(t - 1.0D, 3.0D) + c1 * Math.pow(t - 1.0D, 2.0D);
        }
    },
    OUT_ELASTIC {
        @Override
        public double applyAsDouble(double t) {
            if (t <= 0.0D || t >= 1.0D) {
                return t;
            }
            return Math.pow(2.0D, -10.0D * t) * Math.sin((t * 10.0D - 0.75D) * (2.0D * Math.PI / 3.0D)) + 1.0D;
        }
    };

    /** Eased value for a clamped progress. */
    public double ease(double t) {
        return applyAsDouble(Math.max(0.0D, Math.min(1.0D, t)));
    }
}
