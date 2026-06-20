import { Search } from 'lucide-react';
import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useDebounce } from '../hooks/useDebounce';
import { Input } from './ui';

export function SearchBar() {
  const [query, setQuery] = useState('');
  const navigate = useNavigate();
  const debounced = useDebounce(query, 250);

  return (
    <div className="relative flex-1 max-w-2xl">
      <Search className="pointer-events-none absolute left-3 top-1/2 -translate-y-1/2 text-slate-500" size={16} />
      <Input
        value={query}
        onChange={(event) => setQuery(event.target.value)}
        onKeyDown={(event) => {
          if (event.key === 'Enter') {
            navigate(`/documents?q=${encodeURIComponent(debounced)}`);
          }
        }}
        className="pl-10"
        placeholder="Search files, folders, and people"
      />
    </div>
  );
}
