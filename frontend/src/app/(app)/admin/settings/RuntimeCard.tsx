import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui';
import type { RuntimeInfo } from '@/types/admin';

const minutes = (s: number) => (s % 3600 === 0 ? `${s / 3600} h` : `${Math.round(s / 60)} min`);

/** Facts set at deployment (application properties), shown so nobody has to ask for them. */
export function RuntimeCard({ runtime }: { runtime: RuntimeInfo }) {
  const rows: [string, string][] = [
    ['Business time zone', runtime.businessZone],
    ['Business date today', runtime.businessDate],
    ['Session lifetime', minutes(runtime.sessionLifetimeSeconds)],
    ['Lockout', `${runtime.maxFailedLogins} failed sign-ins lock an account for ${minutes(runtime.lockoutSeconds)}`],
    ['Database schema version', runtime.schemaVersion ?? 'unknown'],
    ['Active profiles', runtime.activeProfiles.length ? runtime.activeProfiles.join(', ') : 'default'],
  ];
  return (
    <Card>
      <CardHeader>
        <CardTitle>Runtime</CardTitle>
        <CardDescription>Read-only. These change with a deployment, not here.</CardDescription>
      </CardHeader>
      <CardContent>
        <dl className="divide-y divide-slate-100 text-sm">
          {rows.map(([k, v]) => (
            <div key={k} className="grid gap-1 py-2 sm:grid-cols-[14rem_1fr]">
              <dt className="text-slate-500">{k}</dt>
              <dd className="text-slate-900">{v}</dd>
            </div>
          ))}
        </dl>
      </CardContent>
    </Card>
  );
}
