package com.example.studyflow.ui.groups;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studyflow.R;
import com.example.studyflow.adapter.GroupAdapter;
import com.example.studyflow.data.model.GroupModel;
import com.example.studyflow.utils.ToastUtils;
import com.example.studyflow.viewmodel.GroupsViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class GroupsFragment extends Fragment {

    private RecyclerView recyclerView;

    private FloatingActionButton btnCreateGroup;

    private ImageView imgJoinGroup;

    private TextInputEditText edtSearch;

    private GroupAdapter adapter;

    private List<GroupModel> groupList;

    private GroupsViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view =
                inflater.inflate(
                        R.layout.fragment_groups,
                        container,
                        false
                );

        initViews(view);

        initViewModel();

        setupRecyclerView();

        observeData();

        setupListeners();

        viewModel.loadGroups();

        return view;
    }

    private void initViews(View view) {

        recyclerView =
                view.findViewById(R.id.rcvGroups);

        btnCreateGroup =
                view.findViewById(R.id.btnCreateGroup);

        imgJoinGroup =
                view.findViewById(R.id.imgJoinGroup);

        edtSearch =
                view.findViewById(R.id.edtSearch);
    }

    private void initViewModel() {

        viewModel =
                new ViewModelProvider(this)
                        .get(GroupsViewModel.class);
    }

    private void setupRecyclerView() {

        groupList = new ArrayList<>();

        adapter =
                new GroupAdapter(
                        requireContext(),
                        groupList
                );

        recyclerView.setLayoutManager(
                new LinearLayoutManager(requireContext())
        );

        recyclerView.setAdapter(adapter);
    }

    private void observeData() {

        viewModel.getGroupsLiveData()
                .observe(getViewLifecycleOwner(), groups -> {

                    groupList.clear();

                    groupList.addAll(groups);

                    adapter.notifyDataSetChanged();
                });
    }

    private void setupListeners() {

        btnCreateGroup.setOnClickListener(v -> {
            showCreateGroupDialog();
        });

        imgJoinGroup.setOnClickListener(v -> {
            showJoinGroupDialog();
        });

        edtSearch.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(CharSequence s,
                                          int start,
                                          int count,
                                          int after) {

            }

            @Override
            public void onTextChanged(CharSequence s,
                                      int start,
                                      int before,
                                      int count) {

                viewModel.filterGroups(
                        s.toString()
                );
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
    }

    private void showCreateGroupDialog() {

        AlertDialog.Builder builder =
                new AlertDialog.Builder(requireContext());

        builder.setTitle("Tạo nhóm học tập");

        View view =
                LayoutInflater.from(requireContext())
                        .inflate(
                                R.layout.dialog_create_group,
                                null
                        );

        EditText edtName =
                view.findViewById(R.id.edtGroupName);

        EditText edtSubject =
                view.findViewById(R.id.edtSubject);

        EditText edtAvatar =
                view.findViewById(R.id.edtAvatar);

        builder.setView(view);

        builder.setPositiveButton(
                "Tạo",
                (dialog, which) -> {

                    String name =
                            edtName.getText()
                                    .toString()
                                    .trim();

                    String subject =
                            edtSubject.getText()
                                    .toString()
                                    .trim();

                    String avatar =
                            edtAvatar.getText()
                                    .toString()
                                    .trim();

                    if (name.isEmpty()) {

                        ToastUtils.show(
                                requireContext(),
                                "Nhập tên nhóm"
                        );

                        return;
                    }

                    viewModel.createGroup(
                            name,
                            subject,
                            avatar
                    );

                    ToastUtils.show(
                            requireContext(),
                            "Tạo nhóm thành công"
                    );
                });

        builder.setNegativeButton(
                "Huỷ",
                null
        );

        builder.show();
    }

    private void showJoinGroupDialog() {

        AlertDialog.Builder builder =
                new AlertDialog.Builder(requireContext());

        builder.setTitle("Tham gia nhóm");

        EditText edt =
                new EditText(requireContext());

        edt.setHint("Nhập mã nhóm");

        edt.setInputType(InputType.TYPE_CLASS_TEXT);

        builder.setView(edt);

        builder.setPositiveButton(
                "Tham gia",
                (dialog, which) -> {

                    String code =
                            edt.getText()
                                    .toString()
                                    .trim()
                                    .toUpperCase();

                    if (code.isEmpty()) {

                        ToastUtils.show(
                                requireContext(),
                                "Nhập mã nhóm"
                        );

                        return;
                    }

                    viewModel.joinGroup(code);

                    ToastUtils.show(
                            requireContext(),
                            "Đang tham gia nhóm..."
                    );
                });

        builder.setNegativeButton(
                "Huỷ",
                null
        );

        builder.show();
    }
}