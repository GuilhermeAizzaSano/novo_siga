document.addEventListener('DOMContentLoaded', function () {
    const wrappers = document.querySelectorAll('[data-autocomplete-url]');
    wrappers.forEach(initAutocomplete);
});

function initAutocomplete(wrapper) {
    const url = wrapper.getAttribute('data-autocomplete-url');
    const iconClass = wrapper.getAttribute('data-autocomplete-icon') || 'ph-magnifying-glass';
    const form = wrapper.closest('form');
    const input = wrapper.querySelector('input[name="termo"]');
    const lista = wrapper.querySelector('[data-autocomplete-list]');

    if (!url || !form || !input || !lista) return;

    let timer = null;
    let controller = null;
    let indiceAtivo = -1;
    let itensAtuais = [];

    function fecharSugestoes() {
        lista.classList.add('hidden');
        lista.replaceChildren();
        indiceAtivo = -1;
        itensAtuais = [];
    }

    function selecionarSugestao(item) {
        input.value = item.titulo;
        fecharSugestoes();
        form.requestSubmit();
    }

    function destacarItem(novoIndice) {
        const opcoes = lista.querySelectorAll('li[data-selectable="true"]');
        if (!opcoes.length) return;
        indiceAtivo = (novoIndice + opcoes.length) % opcoes.length;
        opcoes.forEach((el, idx) => {
            el.classList.toggle('bg-[#2a303c]', idx === indiceAtivo);
        });
    }

    function renderizarSugestoes(sugestoes) {
        lista.replaceChildren();
        indiceAtivo = -1;
        itensAtuais = sugestoes;

        if (!sugestoes.length) {
            const vazio = document.createElement('li');
            vazio.className = 'px-3.5 py-3 text-xs text-slate-400 text-center';
            vazio.textContent = 'Nenhuma sugestão encontrada.';
            lista.appendChild(vazio);
            lista.classList.remove('hidden');
            return;
        }

        sugestoes.forEach((item) => {
            const li = document.createElement('li');
            li.setAttribute('role', 'option');
            li.setAttribute('data-selectable', 'true');
            li.className = 'px-3 py-2.5 flex items-center justify-between gap-3 hover:bg-[#2a303c] cursor-pointer transition-colors';

            const esquerda = document.createElement('div');
            esquerda.className = 'flex items-center gap-2.5 min-w-0';

            const thumb = document.createElement('div');
            thumb.className = 'w-8 h-8 rounded-full bg-[#242933] border border-[#4d5669] flex items-center justify-center overflow-hidden shrink-0';
            if (item.urlImagem) {
                const img = document.createElement('img');
                img.src = item.urlImagem;
                img.alt = item.titulo;
                img.className = 'w-full h-full object-cover';
                thumb.appendChild(img);
            } else {
                const icon = document.createElement('i');
                icon.className = 'ph ' + iconClass + ' text-slate-400 text-sm';
                thumb.appendChild(icon);
            }

            const textos = document.createElement('div');
            textos.className = 'flex flex-col min-w-0';

            const titulo = document.createElement('span');
            titulo.className = 'text-xs font-semibold text-white truncate';
            titulo.textContent = item.titulo || '';

            const subtitulo = document.createElement('span');
            subtitulo.className = 'text-[11px] text-slate-400 truncate';
            subtitulo.textContent = item.subtitulo || '';

            textos.append(titulo, subtitulo);
            esquerda.append(thumb, textos);

            const destaque = document.createElement('span');
            destaque.className = 'text-xs font-semibold font-mono text-emerald-400 shrink-0';
            destaque.textContent = item.destaque || '';

            li.append(esquerda, destaque);
            li.addEventListener('mousedown', function (e) {
                e.preventDefault();
                selecionarSugestao(item);
            });
            lista.appendChild(li);
        });

        lista.classList.remove('hidden');
    }

    input.addEventListener('input', function () {
        clearTimeout(timer);
        if (controller) controller.abort();

        const termo = input.value.trim();
        if (termo.length < 2) {
            fecharSugestoes();
            return;
        }

        timer = setTimeout(function () {
            controller = new AbortController();
            fetch(url + '?termo=' + encodeURIComponent(termo), {
                signal: controller.signal
            })
                .then((res) => (res.ok ? res.json() : []))
                .then(renderizarSugestoes)
                .catch((err) => {
                    if (err.name !== 'AbortError') fecharSugestoes();
                });
        }, 250);
    });

    input.addEventListener('keydown', function (e) {
        if (lista.classList.contains('hidden')) return;
        if (e.key === 'ArrowDown') {
            e.preventDefault();
            destacarItem(indiceAtivo + 1);
        } else if (e.key === 'ArrowUp') {
            e.preventDefault();
            destacarItem(indiceAtivo - 1);
        } else if (e.key === 'Enter' && indiceAtivo >= 0 && itensAtuais[indiceAtivo]) {
            e.preventDefault();
            selecionarSugestao(itensAtuais[indiceAtivo]);
        } else if (e.key === 'Escape') {
            fecharSugestoes();
        }
    });

    document.addEventListener('click', function (e) {
        if (!wrapper.contains(e.target)) {
            fecharSugestoes();
        }
    });
}
