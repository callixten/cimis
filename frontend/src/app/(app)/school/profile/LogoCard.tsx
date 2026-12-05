'use client';

import { useRef, useState } from 'react';
import { ImageUp, School, Trash2 } from 'lucide-react';
import { toast } from 'sonner';

import { Button, Card, CardContent, CardHeader, CardTitle, ConfirmDialog } from '@/components/ui';
import { useDeleteLogo, useUploadLogo } from '@/hooks/rq/useSchool';
import { errorMessage } from '@/lib/api/client';
import { schoolApi } from '@/lib/api/school';

const MAX_BYTES = 512 * 1024;

/** The school logo: a PNG or JPEG of at most 512 KB. */
export function LogoCard({ hasLogo }: { hasLogo: boolean }) {
  const input = useRef<HTMLInputElement>(null);
  const upload = useUploadLogo();
  const remove = useDeleteLogo();
  const [version, setVersion] = useState(() => Date.now());
  const [confirming, setConfirming] = useState(false);

  const choose = async (file: File | undefined) => {
    if (!file) return;
    if (!['image/png', 'image/jpeg'].includes(file.type)) {
      toast.error('Choose a PNG or JPEG image.');
      return;
    }
    if (file.size > MAX_BYTES) {
      toast.error('The logo must be at most 512 KB. Use a smaller image.');
      return;
    }
    try {
      await upload.mutateAsync(file);
      setVersion(Date.now());
      toast.success('Logo updated');
    } catch (e) {
      toast.error(errorMessage(e, 'Could not upload the logo'));
    } finally {
      if (input.current) input.current.value = '';
    }
  };

  return (
    <Card>
      <CardHeader>
        <CardTitle>Logo</CardTitle>
      </CardHeader>
      <CardContent className="flex flex-col items-center gap-3">
        <div className="flex h-32 w-32 items-center justify-center overflow-hidden rounded-lg border border-slate-200 bg-slate-50">
          {hasLogo ? (
            // eslint-disable-next-line @next/next/no-img-element -- served by our API with the session cookie
            <img src={schoolApi.logoUrl(version)} alt="School logo" className="h-full w-full object-contain" />
          ) : (
            <School className="h-12 w-12 text-slate-300" aria-hidden />
          )}
        </div>
        <input
          ref={input}
          type="file"
          accept="image/png,image/jpeg"
          className="hidden"
          onChange={(e) => void choose(e.target.files?.[0])}
        />
        <div className="flex gap-2">
          <Button size="sm" variant="outline" loading={upload.isPending} onClick={() => input.current?.click()}>
            <ImageUp className="h-4 w-4" aria-hidden />
            {hasLogo ? 'Replace' : 'Upload'}
          </Button>
          {hasLogo ? (
            <Button size="sm" variant="outline" onClick={() => setConfirming(true)}>
              <Trash2 className="h-4 w-4" aria-hidden />
              Remove
            </Button>
          ) : null}
        </div>
        <p className="text-center text-xs text-slate-500">PNG or JPEG, at most 512 KB.</p>
      </CardContent>
      <ConfirmDialog
        open={confirming}
        onOpenChange={setConfirming}
        title="Remove the logo?"
        consequence="The school shows without a logo until you upload another."
        pending={remove.isPending}
        confirmLabel="Remove logo"
        tone="danger"
        onConfirm={() =>
          remove.mutate(undefined, {
            onSuccess: () => {
              setConfirming(false);
              toast.success('Logo removed');
            },
            onError: (e) => toast.error(errorMessage(e, 'Could not remove the logo')),
          })
        }
      />
    </Card>
  );
}
