import { NetDTO } from '@/generated-skeleton-api';
import { NavLink } from 'react-router-dom';

type TNetCrumbProps = {
	net: NetDTO;
};

export function NetCrumb({ net }: TNetCrumbProps) {
	return (
		<NavLink to={`/admin/networks/${net.id}`}>
			<div className="flex cursor-pointer items-center gap-3 rounded-md border px-4 py-3 text-sm transition-opacity hover:bg-slate-50">
				<div className="flex-1">
					<div className="font-medium">{net.name}</div>
				</div>
			</div>
		</NavLink>
	);
}
