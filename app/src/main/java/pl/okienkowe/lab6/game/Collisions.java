package pl.okienkowe.lab6.game;

public final class Collisions {
    public static final float NO_COLLISION = -1f;

    private Collisions() {
    }

    public static float resolveCircleRect(MovingCircle body, Rect rect, float restitution) {
        float closestX = clamp(body.x, rect.left, rect.right);
        float closestY = clamp(body.y, rect.top, rect.bottom);
        float dx = body.x - closestX;
        float dy = body.y - closestY;
        float distSq = dx * dx + dy * dy;
        float r = body.radius;
        if (distSq >= r * r) {
            return NO_COLLISION;
        }
        float nx;
        float ny;
        float penetration;
        if (distSq > 1e-10f) {
            float dist = (float) Math.sqrt(distSq);
            nx = dx / dist;
            ny = dy / dist;
            penetration = r - dist;
        } else {
            float toLeft = body.x - rect.left;
            float toRight = rect.right - body.x;
            float toTop = body.y - rect.top;
            float toBottom = rect.bottom - body.y;
            float min = Math.min(Math.min(toLeft, toRight), Math.min(toTop, toBottom));
            if (min == toLeft) {
                nx = -1; ny = 0;
            } else if (min == toRight) {
                nx = 1; ny = 0;
            } else if (min == toTop) {
                nx = 0; ny = -1;
            } else {
                nx = 0; ny = 1;
            }
            penetration = min + r;
        }
        body.x += nx * penetration;
        body.y += ny * penetration;
        return bounce(body, nx, ny, restitution);
    }

    public static float resolveBounds(MovingCircle body, float width, float height, float restitution) {
        float impact = NO_COLLISION;
        float r = body.radius;
        if (body.x < r) {
            body.x = r;
            impact = Math.max(impact, bounce(body, 1, 0, restitution));
        } else if (body.x > width - r) {
            body.x = width - r;
            impact = Math.max(impact, bounce(body, -1, 0, restitution));
        }
        if (body.y < r) {
            body.y = r;
            impact = Math.max(impact, bounce(body, 0, 1, restitution));
        } else if (body.y > height - r) {
            body.y = height - r;
            impact = Math.max(impact, bounce(body, 0, -1, restitution));
        }
        return impact;
    }

    private static float bounce(MovingCircle body, float nx, float ny, float restitution) {
        float vn = body.vx * nx + body.vy * ny;
        if (vn >= 0) {
            return 0f;
        }
        body.vx -= (1 + restitution) * vn * nx;
        body.vy -= (1 + restitution) * vn * ny;
        return -vn;
    }

    public static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
