#!/usr/bin/julia

path = "plt"
mkpath(path)
lua_path = "lua"
mkpath(lua_path)

escape_lua_longstring(s::AbstractString) = replace(String(s), "]]" => "] ]")

function save_lua(id, text)
    clean_text = escape_lua_longstring(text)
    content = "return $(clean_text)\n"
    open(joinpath(lua_path, "$(id).lua"), "w") do io
        write(io, content)
    end
end

using Plots, FFTW
fs=100 #Гц
t_=0:1/fs:3
x(t)=sum(sin(2*pi*i*t) for i in [5, 15, 40])
N=51
N_=0:N-1
fc=25
fm=(N_)*fs/N
H(f) = (f<=fc || f>=fs-fc) ? 1 : 0
H_=H.(fm)

# 2
ones_count = count(==(1.0), H_)
save_lua("1.2", "\"$(ones_count)\"")
savefig(plot(dpi=300, fm, H_, xlabel="\$f\$, Гц", seriestype=:stem, ylabel="\$H(f_m)\$", label="Прототип АЧХ"), path * "/1.2.png")


# 3
h_raw = real(ifft(H_))
savefig(plot(dpi=300, N_.-26, vcat(h_raw[26:N], h_raw[1:25]), seriestype=:stem, xlabel="\$n\$", ylabel="Re", label="Вещественная часть ОДПФ"), path * "/1.3.png")


# 4
M = (N - 1) ÷ 2
h = circshift(h_raw, M)
savefig(plot(dpi=300, N_, h, seriestype=:stem, xlabel="\$n\$", ylabel="\$h(n)\$", label="Импульсная характеристика со сдвигом на M"), path * "/1.4.png")






# 5
save_lua("1.5", "{ " * join([round(i, digits=2) for i in h], ", ") * " }\n")
function filter_fir(n, x, h)
    N = length(h)
    acc = 0.0
    for i in 0:(N - 1)
        idx_x = n - i
        if 1 <= idx_x <= length(x)
            acc += h[i + 1] * x[idx_x]
        end
    end
    return acc
end




# 6
N_fft = 10 * N
h_pad = vcat(h, zeros(N_fft - N))
H_dense = fft(h_pad)
f_dense = (0:N_fft-1) * fs / N_fft
A_resp = abs.(H_dense)
phi_resp = angle.(H_dense)

idx_half = f_dense .<= fs / 2
idx_proto = fm .<= fs / 2

f_half = f_dense[idx_half]
A_half = A_resp[idx_half]


p1 = plot(dpi=300, f_half, A_half, xlabel="\$f\$, Гц", ylabel="\$|H(f)|\$", label="Реальная АЧХ", lw=2)
plot!(p1, fm[idx_proto], H_[idx_proto], seriestype=:stem, label="Прототип АЧХ", color=:red)
savefig(p1, path * "/1.6.1.png")

p2 = plot(dpi=300, f_half, phi_resp[idx_half], xlabel="\$f\$, Гц", ylabel="\$\\phi(f)\$, рад", label="ФЧХ", lw=2)
savefig(p2, path * "/1.6.2.png")


pass_band = A_half[f_half .<= fc - 2]
ripple_max_dev = maximum(abs.(pass_band .- 1.0))
ripple_pp = maximum(pass_band) - minimum(pass_band)

f_start_drop = f_half[findfirst(x -> x < 0.99, A_half)]
idx_first_min = findfirst(i -> i > 1 && A_half[i] < A_half[i-1] && A_half[i] < A_half[i+1] && f_half[i] > fc, 2:length(A_half)-1)
f_end_drop = f_half[idx_first_min + 1]
delta_f = f_end_drop - f_start_drop

stop_band = A_half[f_half .>= f_end_drop]
max_stop_lin = maximum(stop_band)
max_stop_db = 20 * log10(max_stop_lin)

# println("Макс. отклонение от 1 в полосе пропускания: ", round(ripple_max_dev, digits=4))
# println("Размах пульсаций в полосе пропускания: ", round(ripple_pp, digits=4))
# println("Начало спада: ", round(f_start_drop, digits=2), " Гц; конец перехода: ", round(f_end_drop, digits=2), " Гц")
# println("Ширина переходной области Δf: ", round(delta_f, digits=2), " Гц")
# println("Наибольший уровень в полосе подавления: ", round(max_stop_lin, digits=4), " (", round(max_stop_db, digits=2), " дБ)")

save_lua("1.6", "{ \"" * join(["Макс. отклонение от 1 в полосе пропускания: \$$(round(ripple_max_dev, digits=4))\$",
        "Размах пульсаций в полосе пропускания: \$$(round(ripple_pp, digits=4))\$",
        "Начало спада: $(round(f_start_drop, digits=2)) Гц; конец перехода: \$$(round(f_end_drop, digits=2)) Гц\$",
        "Ширина переходной области \$\\\\Delta f\$: \$$(round(delta_f, digits=2))\$ Гц",
        "Наибольший уровень в полосе подавления: \$$(round(max_stop_lin, digits=4))\$ (\$$(round(max_stop_db, digits=2))\$ дБ)"
        ], "\",\n\"") * "\"}")




# 7
cos_= cos.(2 * pi .* N_ ./ (N - 1))
w_rect     = ones(Float64, N)
w_hann     = 0.5 .- 0.5 .* cos_
w_hamming  = 0.54 .- 0.46 .* cos_
w_blackman = 0.42 .- 0.5 .* cos_ .+ 0.08 .* cos.(4 * pi .* N_ ./ (N - 1))

windows = [
    ("Прямоугольное", w_rect),
    ("Ханна",         w_hann),
    ("Хэмминга",      w_hamming),
    ("Блэкмана",      w_blackman)
    ]

idx_half = f_dense .<= fs / 2
f_half = f_dense[idx_half]
h_nowin = h ./ sum(h)
A_nowin_db = 20 .* log10.(max.(abs.(fft(vcat(h_nowin, zeros(N_fft - N))))[idx_half], 1e-12))
p_win = plot(dpi=300, xlabel="\$f\$, Гц", ylabel="\$20\\cdot\\lg|H(f)|\$, дБ", title="Сравнение АЧХ при различных окнах", ylim=(-110, 5), lw=2)
plot!(p_win, f_half, A_nowin_db, label="Без окна", lw=1.5, linestyle=:dash)
win_lines = String[]
for (name, w) in windows
    h_w = h .* w
    h_w ./= sum(h_w)

    H_w = fft(vcat(h_w, zeros(N_fft - N)))
    A_lin = abs.(H_w[idx_half])
    A_db = 20 .* log10.(max.(A_lin, 1e-12))

    plot!(p_win, f_half, A_db, label=name)

    idx_min1 = findfirst(i -> i > 1 && i < length(A_lin) && A_lin[i] < A_lin[i-1] && A_lin[i] < A_lin[i+1] && f_half[i] > fc, 2:length(A_lin)-1) + 1
    f_stop_start = f_half[idx_min1]
    idx_pass_end = findlast(i -> f_half[i] < fc && abs(A_db[i]) <= 0.1, eachindex(f_half))
    f_pass_end = (name == "Прямоугольное") ? f_half[findfirst(i -> f_half[i] > 22.0 && A_lin[i] < 0.99, eachindex(f_half))] : f_half[idx_pass_end]

    local delta_f = f_stop_start - f_pass_end

    pass_region = A_db[f_half .<= f_pass_end]
    ripple_db = maximum(abs.(pass_region))

    stop_region = A_db[f_half .>= f_stop_start]
    local max_stop_db = maximum(stop_region)

#     println("$name: пульсации = $(round(ripple_db, digits=3)) дБ | макс. уровень подавления = $(round(max_stop_db, digits=2)) дБ | Δf ≈ $(round(delta_f, digits=2)) Гц (от $(round(f_pass_end, digits=2)) до $(round(f_stop_start, digits=2)) Гц)")
    push!(win_lines, "{ name = \"$name\", puls = \"\$$(round(ripple_db, digits=3))\$ дБ\", mpd = \"\$$(round(max_stop_db, digits=2))\$ дБ\", df = \"\$$(round(delta_f, digits=2))\$ Гц\"}")
end
save_lua("1.7", "{\n" * join(win_lines, ",\n") * "\n}\n")
savefig(p_win, path * "/1.7.png")









# 8

h_ham = h .* w_hamming
h_ham ./= sum(h_ham)

t_sig = 0:1/fs:(3.0 - 1/fs)
x_sig = x.(t_sig)
y_sig = [filter_fir(n, x_sig, h_ham) for n in eachindex(x_sig)]

idx_zoom = 1:100
p_time = plot(dpi=300, t_sig[idx_zoom], x_sig[idx_zoom], xlabel="\$t\$, с", ylabel="Амплитуда", label="Входной сигнал \$x(t)\$", lw=1.5, alpha=0.7)
plot!(p_time, t_sig[idx_zoom], y_sig[idx_zoom], label="Выходной сигнал \$y(t)\$ (Хэмминг)", lw=2, color=:red)
savefig(p_time, path * "/1.8.1.png")


L = length(x_sig)
f_spec = (0:L-1) * fs / L
idx_spec = f_spec .<= fs / 2

X_mag = abs.(fft(x_sig)) ./ (L / 2)
Y_mag = abs.(fft(y_sig)) ./ (L / 2)
X_mag[1] /= 2; Y_mag[1] /= 2

p_spec = plot(dpi=300, f_spec[idx_spec], X_mag[idx_spec],
  seriestype=:stem, xlabel="\$f\$, Гц", ylabel="Амплитуда",
  label="Спектр входа \$|X(f)|\$", lw=2, alpha=0.7)
plot!(p_spec, f_spec[idx_spec], Y_mag[idx_spec],
  seriestype=:stem, xlabel="\$f\$, Гц", ylabel="Амплитуда",
  label="Спектр выхода \$|Y(f)|\$", lw=2, color=:red)
savefig(p_spec, path * "/1.8.2.png")


best_lag = argmin([sum((x_sig[N+1:end-50] .- y_sig[(N+1+k):(end-50+k)]).^2) for k in 0:50]) - 1
# println("Измеренная задержка выходного сигнала: ", best_lag, " отсчётов (", best_lag / fs, " с)")
# println("Теоретическая задержка M = (N - 1) / 2: ", M, " отсчётов (", M / fs, " с)")

save_lua("1.8", "\"" * join(["Измеренная задержка выходного сигнала: \$$(best_lag)\$ отсчётов (\$$(best_lag / fs)\$ с)","Теоретическая задержка \$M = \\\\frac{N - 1}{2}\$: \$$(M)\$ отсчётов (\$$(M / fs)\$ с)"], ". ") * "\"")







# 9
tau_samples = M
tau_sec = M / fs

# println("Задержка в отсчётах: ", tau_samples)
# println("Временная задержка τ: ", tau_sec, " с (", tau_sec * 1000, " мс)")

save_lua("1.9", "\"" * join(["Задержка в отсчётах: \$$(tau_samples)\$","Временная задержка \$\\\\tau\$: \$$(tau_sec)\$ с (\$$(tau_sec * 1000)\$ мс)"], "\\\\\\\\") * "\"")










### 2




# 1

fc_hp = 30.0

fc_proto = fs / 2 - fc_hp # 20.0 Гц
H_proto = [(f <= fc_proto || f >= fs - fc_proto) ? 1.0 : 0.0 for f in fm]
h_lp = circshift(real(ifft(H_proto)), M)

h_hp = h_lp .* ((-1) .^ (N_ .- M)) .* w_hamming

gain_nyquist = sum(h_hp .* ((-1) .^ (N_ .- M)))
h_hp ./= gain_nyquist

p_hpf_imp = plot(dpi=300, N_, h_hp, seriestype=:stem, xlabel="\$n\$", ylabel="\$h_{hp}(n)\$", title="Импульсная характеристика ФВЧ (\$f_c = 30\$ Гц, Хэмминг)", label="\$h_{hp}(n)\$", lw=1.5)
savefig(p_hpf_imp, path * "/2.1.1.png")


H_hp_dense = fft(vcat(h_hp, zeros(N_fft - N)))
f_dense = (0:N_fft-1) .* fs ./ N_fft
idx_half = f_dense .<= fs / 2
f_half = f_dense[idx_half]
A_hp = abs.(H_hp_dense[idx_half])
A_hp_db = 20 .* log10.(max.(A_hp, 1e-12))

p_hpf_mag = plot(dpi=300, f_half, A_hp, xlabel="\$f\$, Гц", ylabel="\$|H_{hp}(f)|\$", title="АЧХ ФВЧ (\$f_c = 30\$ Гц)", label="\$|H_hp(f)|\$", lw=2)
vline!(p_hpf_mag, [fc_hp], linestyle=:dash, color=:red, label="fc = 30 Гц")
savefig(p_hpf_mag, path * "/2.1.2.png")


p_hpf_db = plot(dpi=300, f_half, A_hp_db, xlabel="\$f\$, Гц", ylabel="\$20\\cdot\\lg|H_{hp}(f)|\$, дБ", title="АЧХ ФВЧ в дБ (\$f_c = 30\$ Гц)", label="АЧХ, дБ", ylim=(-80, 5), lw=2)
vline!(p_hpf_db, [fc_hp], linestyle=:dash, color=:red, label="\$f_c = 30\$ Гц")
savefig(p_hpf_db, path * "/2.1.3.png")






# 2

f1 = 10.0
f2 = 25.0
f0 = (f1 + f2) / 2
fc_proto = (f2 - f1) / 2
w0 = 2 * pi * f0 / fs

H_proto = [(f <= fc_proto || f >= fs - fc_proto) ? 1.0 : 0.0 for f in fm]
h_lp = circshift(real(ifft(H_proto)), M)

h_bpf = h_lp .* (2.0 .* cos.(w0 .* (N_ .- M))) .* w_hamming

f_dense = (0:N_fft-1) .* fs ./ N_fft
idx_half = f_dense .<= fs / 2
f_half = f_dense[idx_half]

H_bpf_raw = abs.(fft(vcat(h_bpf, zeros(N_fft - N))))[idx_half]
pass_mask = (f_half .>= f1) .& (f_half .<= f2)
scale_gain = maximum(H_bpf_raw[pass_mask])
h_bpf ./= scale_gain

p_bpf_imp = plot(dpi=300, N_, h_bpf, seriestype=:stem, xlabel="\$n\$", ylabel="\$h_{bpf}(n)\$", title="Импульсная характеристика ПФ (10–25 Гц, Хэмминг)", label="\$h_{bpf}(n)\$", lw=1.5)
savefig(p_bpf_imp, path * "/2.2.1.png")


A_bpf = abs.(fft(vcat(h_bpf, zeros(N_fft - N))))[idx_half]
A_bpf_db = 20 .* log10.(max.(A_bpf, 1e-12))

p_bpf_mag = plot(dpi=300, f_half, A_bpf, xlabel="\$f\$, Гц", ylabel="\$|H_{bpf}(f)|\$", title="АЧХ полосового фильтра (10–25 Гц)", label="\$|H_{bpf}(f)|\$", lw=2)
vline!(p_bpf_mag, [f1, f2], linestyle=:dash, color=:red, label="Границы 10 и 25 Гц")
savefig(p_bpf_mag, path * "/2.2.2.png")


p_bpf_db = plot(dpi=300, f_half, A_bpf_db, xlabel="\$f\$, Гц", ylabel="\$20\\cdot\\lg|H_{bpf}(f)|\$, дБ", title="АЧХ полосового фильтра в дБ (10–25 Гц)", label="АЧХ, дБ", ylim=(-80, 5), lw=2)
vline!(p_bpf_db, [f1, f2], linestyle=:dash, color=:red, label="Границы 10 и 25 Гц")
savefig(p_bpf_db, path * "/2.2.3.png")





# 3

max_sym_err_hp = maximum(abs.(h_hp .- reverse(h_hp)))
max_sym_err_bpf = maximum(abs.(h_bpf .- reverse(h_bpf)))

# println("Макс. расхождение h_hp(n) и h_hp(N-1-n): ", max_sym_err_hp)
# println("Макс. расхождение h_bpf(n) и h_bpf(N-1-n): ", max_sym_err_bpf)
save_lua("2.3", "\"" * join(["Макс. расхождение \$h_{\\\\text{hp}}(n)\$ и \$h_{\\\\text{hp}}(N-1-n)\$: \$$(round(max_sym_err_hp, sigdigits=3))\$","Макс. расхождение \$h_{\\\\text{bpf}}(n)\$ и \$h_{\\\\text{bpf}}(N-1-n)\$: \$$(round(max_sym_err_bpf,sigdigits=3))\$"], ". ") * "\"")



# 4

filters = [
    ("ФНЧ",       h_ham),
    ("ФВЧ",       h_hp),
    ("Полосовой", h_bpf)
]

steady_range = N:length(x_sig)
L_st = length(steady_range)
f_st = (0:L_st-1) .* fs ./ L_st

freqs_test = [5.0, 15.0, 40.0]

table_lines = String[]
for (name, h_f) in filters
    y_out = [filter_fir(n, x_sig, h_f) for n in eachindex(x_sig)]
    y_steady = y_out[steady_range]

    local Y_mag = abs.(fft(y_steady)) ./ (L_st / 2)
    H_mag = abs.(fft(vcat(h_f, zeros(N_fft - N))))

    row_str = String[]
    for f_target in freqs_test
        idx_dft = argmin(abs.(f_st .- f_target))
        idx_ach = argmin(abs.(f_dense .- f_target))

        amp_meas = round(Y_mag[idx_dft], digits=4)
        amp_calc = round(H_mag[idx_ach], digits=4)
        push!(row_str, "\$$(amp_meas) / $(amp_calc)\$")
    end

    push!(table_lines, "{name = \"$name\", g5 = \"$(row_str[1])\", g15 = \"$(row_str[2])\", g40 = \"$(row_str[3])\"}")
end
save_lua("2.4", "{\n" * join(table_lines, ",\n") * "\n}\n")

# idx_half_st = f_st .<= fs / 2
# X_mag_st = abs.(fft(x_sig[steady_range])) ./ (L_st / 2)
# plots_list = []
# for (title_f, h_f) in filters
#     y_out = [filter_fir(n, x_sig, h_f) for n in eachindex(x_sig)]
#     Y_mag_st = abs.(fft(y_out[steady_range])) ./ (L_st / 2)
#
#     p = plot(dpi=300, f_st[idx_half_st], X_mag_st[idx_half_st],
#              seriestype=:stem, label="Вход", alpha=0.5, lw=1.5,
#              ylabel="Амплитуда", title=title_f)
#     plot!(p, f_st[idx_half_st], Y_mag_st[idx_half_st],
#           seriestype=:stem, label="Выход", color=:red, lw=2)
#     push!(plots_list, p)
# end

# xlabel!(plots_list[end], "f, Гц")
# savefig(plot(dpi=300, plots_list..., layout=(3, 1), size=(800, 700)))
#
