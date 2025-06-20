'use client';

import { ModeConfigDTO } from '@/generated-skeleton-api';

type TProps = {
	modeConfig?: ModeConfigDTO;
	isBig?: boolean;
};

export function ModeConfigSummary({ modeConfig, isBig = false }: TProps) {
	if (!modeConfig) return null;

	const formatBool = (value: boolean | null | undefined) =>
		value === true ? 'On' : value === false ? 'Off' : 'Inherited';

	return (
		<div className={`flex flex-col gap-1 text-muted-foreground ${isBig ? 'text-sm' : 'text-xs'}`}>
			<div>Eco Mode: {formatBool(modeConfig.eco)}</div>
			<div>Night Mode: {formatBool(modeConfig.nightMode)}</div>
			{modeConfig.assignedTimedPlaybacks?.length ? (
				<div>Playbacks: {modeConfig.assignedTimedPlaybacks.length}</div>
			) : null}
		</div>
	);
}
