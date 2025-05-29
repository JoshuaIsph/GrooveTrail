import { PlaylistDTO } from '@/generated-skeleton-api';
import { stateColorMap } from '@/lib';
import { formatDuration } from '@/utilities';
import { MoreHorizontal, Music, PenLine, PlayCircle, Trash2 } from 'lucide-react';
import { useState } from 'react';
import {
	Button,
	Card,
	CardContent,
	CardFooter,
	CardHeader,
	CardTitle,
	DropdownMenu,
	DropdownMenuContent,
	DropdownMenuItem,
	DropdownMenuTrigger,
	Tooltip,
	TooltipContent,
	TooltipProvider,
	TooltipTrigger,
} from '../ui';

type TPlaylistCardProps = {
	playlist: PlaylistDTO;
	onPlay: (playlist: PlaylistDTO) => void;
	onEdit: (playlist: PlaylistDTO) => void;
	onEditSongs: (playlist: PlaylistDTO) => void;
	onDelete: (playlist: PlaylistDTO) => void;
};

export function PlaylistCard({ playlist, onPlay, onEdit, onEditSongs, onDelete }: TPlaylistCardProps) {
	const [menuOpen, setMenuOpen] = useState(false);
	return (
		<Card className="overflow-hidden">
			<CardHeader className="pb-2">
				<div className="flex items-start justify-between">
					<div className="flex items-center space-x-2">
						{playlist.state && (
							<TooltipProvider>
								<Tooltip>
									<TooltipTrigger asChild>
										<span className={`h-3 w-3 rounded-sm ${stateColorMap[playlist.state]}`} />
									</TooltipTrigger>
									<TooltipContent>
										<p className="capitalize">{playlist.state.toLowerCase()}</p>
									</TooltipContent>
								</Tooltip>
							</TooltipProvider>
						)}
						<CardTitle className="text-xl">{playlist.name}</CardTitle>
					</div>

					<DropdownMenu
						open={menuOpen}
						onOpenChange={setMenuOpen}
					>
						<DropdownMenuTrigger asChild>
							<Button
								variant="ghost"
								size="icon"
							>
								<MoreHorizontal className="h-5 w-5" />
							</Button>
						</DropdownMenuTrigger>
						<DropdownMenuContent align="end">
							<DropdownMenuItem
								onClick={() => {
									setMenuOpen(false);
									onPlay(playlist);
								}}
							>
								<PlayCircle className="mr-2 h-4 w-4" />
								Play
							</DropdownMenuItem>

							{playlist.isOwnedByUser && (
								<>
									<DropdownMenuItem
										onClick={() => {
											setMenuOpen(false);
											onEdit(playlist);
										}}
									>
										<PenLine className="mr-2 h-4 w-4" />
										Edit
									</DropdownMenuItem>
									<DropdownMenuItem
										onClick={() => {
											setMenuOpen(false);
											onEditSongs(playlist);
										}}
									>
										<Music className="mr-2 h-4 w-4" />
										Edit Songs
									</DropdownMenuItem>
									<DropdownMenuItem
										className="text-destructive"
										onClick={() => {
											setMenuOpen(false);
											onDelete(playlist);
										}}
									>
										<Trash2 className="mr-2 h-4 w-4 text-destructive" />
										Delete
									</DropdownMenuItem>
								</>
							)}
						</DropdownMenuContent>
					</DropdownMenu>
				</div>
			</CardHeader>

			<CardContent>
				<p className="text-sm text-muted-foreground">{playlist.description}</p>
				<div className="mt-4 flex items-center text-sm text-muted-foreground">
					<span>{playlist?.songs?.length ?? 0} songs</span>
					<span className="mx-2">•</span>
					<span>{formatDuration(playlist?.songs)}</span>
				</div>
			</CardContent>
			<CardFooter className="pb-4 pt-2">
				<Button
					variant="outline"
					className="w-full"
					onClick={() => onPlay(playlist)}
				>
					<PlayCircle className="mr-2 h-4 w-4" />
					Play Playlist
				</Button>
			</CardFooter>
		</Card>
	);
}
