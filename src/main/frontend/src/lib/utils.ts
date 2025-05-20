import { PlaylistDTOStateEnum } from '@/generated-skeleton-api';
import { clsx, type ClassValue } from 'clsx';
import { twMerge } from 'tailwind-merge';

export function cn(...inputs: ClassValue[]) {
	return twMerge(clsx(inputs));
}

export const stateColorMap: Record<PlaylistDTOStateEnum, string> = {
	DRAFT: 'bg-gray-400',
	PRIVATE: 'bg-yellow-500',
	PUBLIC: 'bg-green-500',
};
