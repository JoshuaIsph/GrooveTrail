'use client';

import { Button, Card, CardContent, CardHeader, CardTitle, Input, Label, Separator, Switch } from '@/components/ui';
import type { ModeConfigDTO, TimedPlaybackDTO } from '@/generated-skeleton-api';
import { formatLocalTime, parseLocalTime } from '@/lib';
import { Clock, PenLine, Plus, Trash2 } from 'lucide-react';
import { useState } from 'react';
import { TimedPlaybackDialog } from './TimedPlaybackDialog';

type TModeConfigPanelProps = {
	modeConfig: ModeConfigDTO;
	onSave: (modeConfig: ModeConfigDTO) => void;
};

export function ModeConfigPanel({ modeConfig, onSave }: TModeConfigPanelProps) {
	const [config, setConfig] = useState<ModeConfigDTO>(modeConfig);

	const [isEditing, setIsEditing] = useState(false);
	const [showPlaybackDialog, setShowPlaybackDialog] = useState(false);
	const [selectedPlaybackIndex, setSelectedPlaybackIndex] = useState<number | null>(null);

	const handleSave = () => {
		onSave(config);
		setIsEditing(false);
	};

	const handleAddTimedPlayback = () => {
		setSelectedPlaybackIndex(null);
		setShowPlaybackDialog(true);
	};

	const handleEditTimedPlayback = (index: number) => {
		setSelectedPlaybackIndex(index);
		setShowPlaybackDialog(true);
	};

	const handleRemoveTimedPlayback = (index: number) => {
		const updatedPlaybacks = [...(config.assignedTimedPlaybacks ?? [])];
		updatedPlaybacks.splice(index, 1);

		setConfig({
			...config,
			assignedTimedPlaybacks: updatedPlaybacks,
		});
	};

	const handleSaveTimedPlayback = (playback: TimedPlaybackDTO) => {
		const updatedPlaybacks = [...(config.assignedTimedPlaybacks ?? [])];

		if (selectedPlaybackIndex !== null) {
			updatedPlaybacks[selectedPlaybackIndex] = playback;
		} else {
			updatedPlaybacks.push(playback);
		}

		setConfig({
			...config,
			assignedTimedPlaybacks: updatedPlaybacks,
		});

		setShowPlaybackDialog(false);
	};

	return (
		<>
			<Card>
				<CardHeader>
					<div className="flex items-center justify-between">
						<CardTitle>Mode Configuration</CardTitle>
						{!isEditing ? (
							<Button onClick={() => setIsEditing(true)}>Edit</Button>
						) : (
							<div className="flex gap-2">
								<Button
									variant="outline"
									onClick={() => setIsEditing(false)}
								>
									Cancel
								</Button>
								<Button onClick={() => void handleSave()}>Save</Button>
							</div>
						)}
					</div>
				</CardHeader>
				<CardContent className="space-y-6">
					<div className="space-y-4">
						<div className="flex items-center justify-between">
							<div className="space-y-0.5">
								<Label htmlFor="eco-mode">Eco Mode</Label>
								<p className="text-sm text-muted-foreground">
									Automatically turn off devices after a period of inactivity
								</p>
							</div>
							<Switch
								id="eco-mode"
								checked={config.eco}
								onCheckedChange={(checked) => setConfig({ ...config, eco: checked })}
								disabled={!isEditing}
							/>
						</div>

						{config.eco && (
							<div className="ml-6 space-y-2">
								<Label htmlFor="timeout">Timeout (minutes)</Label>
								<Input
									id="timeout"
									type="number"
									value={config.timeout}
									onChange={(e) => setConfig({ ...config, timeout: Number.parseInt(e.target.value) })}
									disabled={!isEditing}
									className="max-w-xs"
								/>
							</div>
						)}
					</div>

					<Separator />

					<div className="space-y-4">
						<div className="flex items-center justify-between">
							<div className="space-y-0.5">
								<Label htmlFor="night-mode">Night Mode</Label>
								<p className="text-sm text-muted-foreground">Automatically adjust volume during night hours</p>
							</div>
							<Switch
								id="night-mode"
								checked={config.nightMode}
								onCheckedChange={(checked) => setConfig({ ...config, nightMode: checked })}
								disabled={!isEditing}
							/>
						</div>

						{config.nightMode && (
							<div className="ml-6 grid grid-cols-2 gap-4">
								<div className="space-y-2">
									<Label htmlFor="night-start">Start Time</Label>
									<Input
										id="night-start"
										type="time"
										disabled={!isEditing}
										value={formatLocalTime(config.nightStartTime)}
										onChange={(e) => setConfig({ ...config, nightStartTime: parseLocalTime(e.target.value) })}
									/>
								</div>
								<div className="space-y-2">
									<Label htmlFor="night-end">End Time</Label>
									<Input
										id="night-end"
										type="time"
										disabled={!isEditing}
										value={formatLocalTime(config.nightEndTime)}
										onChange={(e) => setConfig({ ...config, nightEndTime: parseLocalTime(e.target.value) })}
									/>
								</div>
							</div>
						)}
					</div>

					<Separator />

					<div className="space-y-4">
						<div className="flex items-center justify-between">
							<h3 className="text-lg font-medium">Timed Playbacks</h3>
							{isEditing && (
								<Button
									onClick={handleAddTimedPlayback}
									variant="outline"
									size="sm"
								>
									<Plus className="mr-2 h-4 w-4" />
									Add Playback
								</Button>
							)}
						</div>

						{!config.assignedTimedPlaybacks || config.assignedTimedPlaybacks.length === 0 ? (
							<div className="flex flex-col items-center justify-center py-6 text-center">
								<Clock className="mb-4 h-10 w-10 text-muted-foreground" />
								<p className="mb-2 text-muted-foreground">No timed playbacks configured</p>
								{isEditing && (
									<Button
										onClick={handleAddTimedPlayback}
										variant="outline"
										size="sm"
									>
										Add Playback
									</Button>
								)}
							</div>
						) : (
							<div className="space-y-4">
								{config.assignedTimedPlaybacks?.map((playback, index) => (
									<Card
										key={index}
										className="relative"
									>
										{isEditing && (
											<div className="absolute right-2 top-2 flex gap-2">
												<Button
													variant="outline"
													size="icon"
													className="h-6 w-6"
													onClick={() => handleEditTimedPlayback(index)}
												>
													<PenLine className="h-4 w-4" />
												</Button>
												<Button
													variant="destructive"
													size="icon"
													className="h-6 w-6"
													onClick={() => handleRemoveTimedPlayback(index)}
												>
													<Trash2 className="h-4 w-4" />
												</Button>
											</div>
										)}
										<CardContent className="pt-6">
											<div className="space-y-2">
												<h4 className="font-medium">{playback.name}</h4>
												<div className="flex items-center gap-2 text-sm">
													<Clock className="h-4 w-4 text-muted-foreground" />
													<span>
														{formatLocalTime(playback.startTime)} - {formatLocalTime(playback.endTime)}
													</span>
												</div>
												{playback.playlistId && (
													<div className="text-sm text-muted-foreground">Playlist ID: {playback.playlistId}</div>
												)}
											</div>
										</CardContent>
									</Card>
								))}
							</div>
						)}
					</div>
				</CardContent>
			</Card>

			<TimedPlaybackDialog
				visible={showPlaybackDialog}
				playback={
					selectedPlaybackIndex !== null ? (config.assignedTimedPlaybacks?.[selectedPlaybackIndex] ?? null) : null
				}
				isNewPlayback={selectedPlaybackIndex === null}
				onHide={() => setShowPlaybackDialog(false)}
				onSubmit={handleSaveTimedPlayback}
			/>
		</>
	);
}
