'use client';

import {
	Button,
	Card,
	CardContent,
	CardHeader,
	CardTitle,
	Checkbox,
	Input,
	Label,
	Separator,
	Switch,
	Tooltip,
	TooltipContent,
	TooltipTrigger,
} from '@/components/ui';
import { useUser } from '@/Contexts';
import { ModeConfigDTO, TimedPlaybackDTO } from '@/generated-skeleton-api';
import { formatLocalTime, parseLocalTime } from '@/lib';
import { Check, Clock, Info, PenLine, Plus, Trash2, X } from 'lucide-react';
import { useCallback, useEffect, useMemo, useState } from 'react';
import { TimedPlaybackPickerDialog } from './TimedPlaybackPickerDialog';

type TModeConfigPanelProps = {
	modeConfig: ModeConfigDTO;
	netId: number;
	onSave: (modeConfig: ModeConfigDTO) => void;
	isInNet?: boolean;
	deferSave?: boolean;
};

function InheritTooltip() {
	return (
		<Tooltip delayDuration={0}>
			<TooltipTrigger asChild>
				<button
					type="button"
					aria-label="Inheritance info"
					className="text-muted-foreground hover:text-foreground"
				>
					<Info className="h-3 w-3" />
				</button>
			</TooltipTrigger>

			<TooltipContent
				side="top"
				className="max-w-xs text-xs leading-snug"
			>
				<div className="text-nowrap">
					<strong className="mb-1">Mode Settings inheritance chain</strong>
					<br />
					<span className="font-mono">Net ➜ Cluster ➜ Room</span>
					<br />
					• Rooms inherit their mode settings from their Cluster.
					<br />• Clusters inherit from the Net.
				</div>
			</TooltipContent>
		</Tooltip>
	);
}

export function ModeConfigPanel({
	modeConfig,
	netId,
	onSave,
	isInNet = false,
	deferSave = false,
}: TModeConfigPanelProps) {
	const { isNetAdmin, isSysAdmin } = useUser();
	const isAdmin = isSysAdmin() || isNetAdmin();

	const [localConfig, setLocalConfig] = useState<ModeConfigDTO>(modeConfig);
	const [isEditing, setIsEditing] = useState(false);
	const [showPicker, setShowPicker] = useState(false);

	useEffect(() => {
		if (deferSave) {
			setLocalConfig(modeConfig);
		}
	}, [modeConfig, deferSave]);

	const currentConfig = deferSave ? localConfig : modeConfig;
	const isEcoInherited = currentConfig.eco === null || currentConfig.eco === undefined;
	const isNightInherited = currentConfig.nightMode === null || currentConfig.nightMode === undefined;

	const applyChange = useCallback(
		(patch: Partial<ModeConfigDTO>) => {
			if (!isAdmin) {
				const { eco, timeout, ...rest } = patch;
				patch = rest;
			}

			if (deferSave) {
				setLocalConfig((c) => ({ ...c, ...patch }));
			} else {
				onSave({ ...modeConfig, ...patch });
			}
		},
		[deferSave, modeConfig, isAdmin, onSave]
	);

	const handleSave = useCallback(() => {
		onSave(localConfig);
		setIsEditing(false);
	}, [localConfig, onSave]);

	const addPlayback = (tp: TimedPlaybackDTO) => {
		applyChange({
			assignedTimedPlaybacks: [...(currentConfig.assignedTimedPlaybacks ?? []), tp],
		});
		setShowPicker(false);
	};

	const removePlayback = (id?: number) => {
		if (id == null) return;
		applyChange({
			assignedTimedPlaybacks: (currentConfig.assignedTimedPlaybacks ?? []).filter((x) => x.id !== id),
		});
	};

	const isEcoValid: boolean = useMemo(() => {
		if (currentConfig.eco !== true) return true;

		return typeof currentConfig.timeout === 'number' && !Number.isNaN(currentConfig.timeout);
	}, [currentConfig.eco, currentConfig.timeout]);

	const isNightValid: boolean = useMemo(() => {
		if (currentConfig.nightMode !== true) return true;

		const { nightStartTime, nightEndTime } = currentConfig;

		const hasValue = (v: unknown): v is string =>
			v !== null && v !== undefined && (typeof v === 'string' ? v.trim() !== '' : true);

		return hasValue(nightStartTime) && hasValue(nightEndTime);
	}, [currentConfig]);

	const isFormValid: boolean = isEcoValid && isNightValid;

	return (
		<>
			<Card>
				<CardHeader>
					<div className="flex items-center justify-between">
						<CardTitle>Mode Configuration</CardTitle>

						{deferSave ? (
							!isEditing ? (
								<Button onClick={() => setIsEditing(true)}>
									<PenLine /> Edit
								</Button>
							) : (
								<div className="flex gap-2">
									<Button
										variant="outline"
										onClick={() => {
											setLocalConfig(modeConfig);
											setIsEditing(false);
										}}
									>
										<X /> Cancel
									</Button>
									<Button
										onClick={handleSave}
										disabled={!isFormValid}
									>
										<Check /> Save
									</Button>
								</div>
							)
						) : null}
					</div>
				</CardHeader>

				<CardContent className="space-y-6">
					{isAdmin && (
						<>
							<div className="space-y-4">
								<div className="flex items-center justify-between">
									<div className="space-y-0.5">
										<Label htmlFor="eco-mode">Eco Mode</Label>
										<p className="text-sm text-muted-foreground">
											Automatically turn off devices after a period of inactivity
										</p>
									</div>
									<div className="flex items-center gap-3">
										<Switch
											id="eco-mode"
											checked={currentConfig.eco === true}
											onCheckedChange={(chk) => applyChange({ eco: chk })}
											disabled={isEcoInherited || (deferSave && !isEditing)}
										/>

										{!isInNet && (
											<div className="flex items-center gap-1">
												<Checkbox
													id="eco-inherit"
													checked={isEcoInherited}
													onCheckedChange={(chk) => applyChange({ eco: chk ? undefined : false })}
													disabled={deferSave && !isEditing}
												/>
												<Label
													htmlFor="eco-inherit"
													className="text-xs"
												>
													Inherit
												</Label>
												<InheritTooltip />
											</div>
										)}
									</div>
								</div>
								{currentConfig.eco && (
									<div className="ml-6 space-y-2">
										<Label htmlFor="timeout">Timeout (seconds)</Label>
										<Input
											id="timeout"
											type="number"
											value={currentConfig.timeout ?? ''}
											onChange={(e) => applyChange({ timeout: parseInt(e.target.value, 10) })}
											disabled={deferSave && !isEditing}
											className="max-w-xs"
										/>
									</div>
								)}
							</div>

							<Separator />
						</>
					)}

					<div className="space-y-4">
						<div className="flex items-center justify-between">
							<div className="space-y-0.5">
								<Label htmlFor="night-mode">Night Mode</Label>
								<p className="text-sm text-muted-foreground">Automatically adjust volume during night hours</p>
							</div>
							<div className="flex items-center gap-3">
								<Switch
									id="night-mode"
									checked={currentConfig.nightMode === true}
									onCheckedChange={(chk) => applyChange({ nightMode: chk })}
									disabled={isNightInherited || (deferSave && !isEditing)}
								/>

								{!isInNet && (
									<div className="flex items-center gap-1">
										<Checkbox
											id="night-inherit"
											checked={isNightInherited}
											onCheckedChange={(chk) => applyChange({ nightMode: chk ? undefined : false })}
											disabled={deferSave && !isEditing}
										/>
										<Label
											htmlFor="night-inherit"
											className="text-xs"
										>
											Inherit
										</Label>
										<InheritTooltip />
									</div>
								)}
							</div>
						</div>
						{currentConfig.nightMode === true && (
							<div className="ml-6 grid grid-cols-2 gap-4">
								<div className="space-y-2">
									<Label htmlFor="night-start">Start Time</Label>
									<Input
										id="night-start"
										type="time"
										disabled={deferSave && !isEditing}
										value={
											typeof currentConfig.nightStartTime === 'string'
												? currentConfig.nightStartTime
												: formatLocalTime(currentConfig.nightStartTime)
										}
										onChange={(e) =>
											applyChange({
												nightStartTime: parseLocalTime(e.target.value),
											})
										}
									/>
								</div>
								<div className="space-y-2">
									<Label htmlFor="night-end">End Time</Label>
									<Input
										id="night-end"
										type="time"
										disabled={deferSave && !isEditing}
										value={
											typeof currentConfig.nightEndTime === 'string'
												? currentConfig.nightEndTime
												: formatLocalTime(currentConfig.nightEndTime)
										}
										onChange={(e) =>
											applyChange({
												nightEndTime: parseLocalTime(e.target.value),
											})
										}
									/>
								</div>
							</div>
						)}
					</div>

					<Separator />

					<div className="space-y-4">
						<div className="flex items-center justify-between">
							<h3 className="text-lg font-medium">Timed Playbacks</h3>
							<Button
								type="button"
								variant="outline"
								size="sm"
								onClick={() => setShowPicker(true)}
								disabled={deferSave && !isEditing}
							>
								<Plus /> Add Playback
							</Button>
						</div>

						{!currentConfig.assignedTimedPlaybacks || currentConfig.assignedTimedPlaybacks.length === 0 ? (
							<div className="flex flex-col items-center justify-center py-6 text-center">
								<Clock className="mb-4 h-10 w-10 text-muted-foreground" />
								<p className="mb-2 text-muted-foreground">No timed playbacks configured</p>
							</div>
						) : (
							<div className="overflow-hidden rounded-md">
								{currentConfig.assignedTimedPlaybacks.map((tp) => (
									<div
										key={tp.id}
										className="flex items-center justify-between border-b p-2 last:border-b-0 hover:bg-muted"
									>
										<div>
											<div className="font-medium">{tp.name}</div>
											<div className="text-sm text-muted-foreground">
												{(tp.startTime as string).substring(0, 5)} – {(tp.endTime as string).substring(0, 5)}
											</div>
										</div>
										<Button
											type="button"
											size="icon"
											variant="destructive"
											onClick={() => removePlayback(tp.id)}
											disabled={deferSave && !isEditing}
										>
											<Trash2 className="h-4 w-4" />
										</Button>
									</div>
								))}
							</div>
						)}
					</div>
				</CardContent>
			</Card>

			<TimedPlaybackPickerDialog
				isOpen={showPicker}
				onClose={() => setShowPicker(false)}
				existingIds={currentConfig.assignedTimedPlaybacks?.map((tp) => tp.id!) ?? []}
				netId={netId}
				onSelect={addPlayback}
			/>
		</>
	);
}
