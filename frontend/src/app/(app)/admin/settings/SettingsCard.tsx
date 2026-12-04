'use client';

import { useState } from 'react';
import { toast } from 'sonner';

import { Button, Card, CardContent, CardDescription, CardHeader, CardTitle, FieldError, Input, Label } from '@/components/ui';
import { useUpdateSetting } from '@/hooks/rq/useAdminSystem';
import { errorMessage } from '@/lib/api/client';
import type { Setting } from '@/types/admin';

function SettingRow({ setting }: { setting: Setting }) {
  const [value, setValue] = useState(setting.value);
  const [error, setError] = useState<string | null>(null);
  const update = useUpdateSetting();
  const id = `setting-${setting.key}`;
  const changed = value.trim() !== setting.value;

  const save = async () => {
    setError(null);
    try {
      await update.mutateAsync({ key: setting.key, value: value.trim() });
      toast.success(`${setting.label} saved. Forecasts use it from now on.`);
    } catch (e) {
      setError(errorMessage(e, 'Could not save the setting'));
    }
  };

  return (
    <div className="grid gap-2 border-b border-slate-100 py-4 last:border-0 sm:grid-cols-[1fr_12rem] sm:items-start">
      <div>
        <Label htmlFor={id} className="font-semibold text-slate-900">
          {setting.label}
        </Label>
        <p className="text-sm text-slate-500">{setting.description}</p>
        <p className="mt-1 text-xs text-slate-400">
          Allowed {setting.min} to {setting.max} · default {setting.defaultValue}
          {setting.updatedAt ? ` · changed ${new Date(setting.updatedAt).toLocaleString('en-GB')}` : ''}
        </p>
      </div>
      <div>
        <div className="flex gap-2">
          <Input
            id={id}
            inputMode={setting.type === 'INTEGER' ? 'numeric' : 'decimal'}
            value={value}
            onChange={(e) => setValue(e.target.value)}
          />
          <Button onClick={() => void save()} disabled={!changed} loading={update.isPending}>
            Save
          </Button>
        </div>
        <FieldError>{error ?? undefined}</FieldError>
      </div>
    </div>
  );
}

/** The two forecast knobs (CompletionForecaster): every status figure moves when one changes. */
export function SettingsCard({ settings }: { settings: Setting[] }) {
  return (
    <Card>
      <CardHeader>
        <CardTitle>Forecast settings</CardTitle>
        <CardDescription>
          How recent pace is measured and how far behind counts as at risk. Each change is audited.
        </CardDescription>
      </CardHeader>
      <CardContent>
        {settings.map((s) => (
          // Keyed by value so a saved change resets the field to the server's copy.
          <SettingRow key={`${s.key}:${s.value}`} setting={s} />
        ))}
      </CardContent>
    </Card>
  );
}
