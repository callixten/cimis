'use client';

import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { toast } from 'sonner';

import {
  Button,
  Card,
  CardContent,
  CardHeader,
  CardTitle,
  FieldError,
  Input,
  Label,
  SelectField,
  Textarea,
} from '@/components/ui';
import { useAssignments, useSyllabus } from '@/hooks/rq/useTeacher';
import { useRecordLesson } from '@/hooks/rq/useTeachingRecords';
import { errorMessage } from '@/lib/api/client';
import { todayIso } from '@/lib/format';

const schema = z.object({
  assignmentId: z.string().min(1, 'Choose a class and subject'),
  topicId: z.string().min(1, 'Choose the topic taught'),
  taughtOn: z.string().min(1, 'Enter the date').refine((d) => d <= todayIso(), 'Cannot be in the future'),
  periods: z.coerce.number<number>().int().min(1, 'At least 1 period').max(10, 'At most 10 periods'),
  contentCovered: z.string().trim().min(3, 'Say briefly what was covered').max(1000),
  remarks: z.string().max(1000).optional(),
});

type FormValues = z.infer<typeof schema>;

export function RecordLessonForm() {
  const assignments = useAssignments();
  const record = useRecordLesson();

  const {
    register,
    control,
    handleSubmit,
    watch,
    reset,
    formState: { errors },
  } = useForm<FormValues>({
    resolver: zodResolver(schema),
    defaultValues: { assignmentId: '', topicId: '', taughtOn: todayIso(), periods: 1, contentCovered: '', remarks: '' },
  });

  const assignmentId = watch('assignmentId');
  // The topics of the chosen syllabus, with their progress, so a finished topic is visibly so.
  const syllabus = useSyllabus(assignmentId || undefined);

  const onSubmit = async (values: FormValues) => {
    try {
      await record.mutateAsync(values);
      toast.success('Lesson recorded. It counts once your head teacher validates it.');
      reset({ ...values, topicId: values.topicId, contentCovered: '', remarks: '', periods: 1 });
    } catch (error) {
      toast.error(errorMessage(error, 'Could not record the lesson'));
    }
  };

  return (
    <Card>
      <CardHeader>
        <CardTitle>New lesson record</CardTitle>
      </CardHeader>
      <CardContent>
        <form onSubmit={handleSubmit(onSubmit)} noValidate className="space-y-4">
          <div>
            <Label htmlFor="assignmentId">Class and subject</Label>
            <SelectField
              control={control}
              name="assignmentId"
              id="assignmentId"
              placeholder={assignments.isLoading ? 'Loading…' : 'Choose a class and subject'}
              options={(assignments.data ?? []).map((a) => ({
                value: a.assignmentId,
                label: `${a.subjectName} · ${a.classGroupName}`,
                hint: a.gradeName,
              }))}
            />
            <FieldError>{errors.assignmentId?.message}</FieldError>
          </div>

          <div>
            <Label htmlFor="topicId">Topic</Label>
            <SelectField
              control={control}
              name="topicId"
              id="topicId"
              disabled={!assignmentId}
              placeholder={assignmentId ? 'Choose the topic taught' : 'Choose a class first'}
              options={(syllabus.data?.topics ?? []).map((t) => ({
                value: t.topicId,
                label: `${t.unitNo}.${t.topicNo} ${t.title}`,
                hint: `${t.completedPeriods}/${t.plannedPeriods} periods validated`,
              }))}
            />
            <FieldError>{errors.topicId?.message}</FieldError>
          </div>

          <div className="grid grid-cols-2 gap-3">
            <div>
              <Label htmlFor="taughtOn">Date taught</Label>
              <Input id="taughtOn" type="date" max={todayIso()} {...register('taughtOn')} />
              <FieldError>{errors.taughtOn?.message}</FieldError>
            </div>
            <div>
              <Label htmlFor="periods">Periods</Label>
              <Input id="periods" type="number" min={1} max={10} inputMode="numeric" {...register('periods')} />
              <FieldError>{errors.periods?.message}</FieldError>
            </div>
          </div>

          <div>
            <Label htmlFor="contentCovered">Content covered</Label>
            <Textarea id="contentCovered" placeholder="e.g. Adding fractions with unlike denominators" {...register('contentCovered')} />
            <FieldError>{errors.contentCovered?.message}</FieldError>
          </div>

          <div>
            <Label htmlFor="remarks">Remarks (optional)</Label>
            <Textarea id="remarks" className="min-h-16" {...register('remarks')} />
          </div>

          <Button type="submit" className="w-full" loading={record.isPending}>
            Submit for validation
          </Button>
        </form>
      </CardContent>
    </Card>
  );
}
